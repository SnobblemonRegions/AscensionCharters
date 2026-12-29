package com.ascensionlib.charter;

import com.ascensionlib.atlas.AtlasPortals;
import com.ascensionlib.atlas.BossFights;
import com.ascensionlib.atlas.Keepers;
import com.ascensionlib.atlas.TornCharters;
import com.ascensionlib.constellation.ConstellationNet;
import com.ascensionlib.constellation.StarItems;
import com.ascensionlib.feature.AscensionFeature;
import com.ascensionlib.feature.FeatureEvents;
import com.ascensionlib.feature.Features;
import com.ascensionlib.research.FieldResearchRuntime;
import com.ascensionlib.research.ResearchCommands;
import com.ascensionlib.research.ResearchLocks;
import com.ascensionlib.station.CaptureTickets;
import com.ascensionlib.station.LandmarkCommands;
import com.ascensionlib.station.Trophies;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Charters and their islands, the stations, Field Research and the constellations, plugged into AscensionLib. */
public final class ChartersFeature implements AscensionFeature {
    private static final Logger LOG = LoggerFactory.getLogger("ascensionlib");

    @Override public void register() {
        // the constellation bosses: their rules, bars and forms
        BossFights.install();
        Features.addBossRules(BossFights::effects);
        ServerTickEvents.END_SERVER_TICK.register(BossFights::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> BossFights.clear());
        ConstellationNet.register();
        // Field Research: the species catalog, raid and Laboratory research, the Bench locks; it also starts the stations and the Atlas.
        FieldResearchRuntime.register();
        com.ascensionlib.Departures.onLeave((server, player) -> ConstellationNet.forget(player.getUUID()));

        // /ascend research [family <species> | drive <species>]: the player's Field Research (docs/FIELD-RESEARCH-DESIGN.md).
        Features.addCommand(ResearchCommands::player);
        Features.addAdminCommand(ResearchCommands::admin);
        Features.addAdminCommand(LandmarkCommands::admin);
        Features.addAdminCommand(CharterCommands::admin);
        Features.addTestCommand(com.ascensionlib.research.RaidResearchTestCommand::node);
        Features.addTestCommand(com.ascensionlib.research.SerumCaptureTestCommand::node);
        Features.addTestCommand(com.ascensionlib.research.BenchTestCommand::node);
        Features.addTestCommand(com.ascensionlib.research.GoalTestCommand::node);
        Features.addTestCommand(com.ascensionlib.research.BeaconTestCommand::node);
        Features.addTestCommand(com.ascensionlib.station.StationTestCommand::node);
        Features.addTestCommand(com.ascensionlib.atlas.ExpeditionTestCommand::node);

        Features.addTestCommand(com.ascensionlib.atlas.BossFightCommand::node);
        Features.addTestCommand(com.ascensionlib.atlas.LegendTestCommand::node);

        Features.addBusy(ResearchLocks::reason);
        Features.setWildCatch(CaptureTickets::acquireWithTicket);
        Features.setStarItem(StarItems::create);
        Features.setResearch(new Features.Research() {
            @Override public double raidCatchChance(UUID player, String speciesId, double base) { return FieldResearchRuntime.raidCatchChance(player, speciesId, base); }

            @Override public int familyLevel(UUID player, String speciesId) { return FieldResearchRuntime.familyLevel(player, speciesId); }

            @Override public boolean fullyResearched(UUID player, String speciesId) { return FieldResearchRuntime.fullyResearched(player, speciesId); }
        });

        Features.setSeasonAtlas(new Features.SeasonAtlas() {
            @Override public String torn(UUID player) { return TornCharters.view(player); }

            @Override public String firstCharter(UUID player) { return AtlasPortals.firstCharterView(player); }

            @Override public List<String> keepersMet(UUID player) { return Keepers.met(player); }

            @Override public void resetTorn(UUID player, int number) { TornCharters.reset(player, number); }
        });

        FeatureEvents.RAID_WON.register(FieldResearchRuntime::raidWon);
        FeatureEvents.LAB_SEARCHED.register(FieldResearchRuntime::labSearched);
        FeatureEvents.PLACE_CHEST_OPENED.register(CharterMaterials::payPlaceChest);
        FeatureEvents.COLOSSUS_BEATEN.register(Trophies::won);
        FeatureEvents.METEOR_PAID.register((server, store, encounterId, size, player) -> {
            // three payments of their own: one that fails must not take the others with it
            try {
                AtlasPortals.payFirstCharter(server, store, player);
            } catch (RuntimeException failure) {                           // the next meteor tries again
                LOG.error("The first Charter of {} could not be paid", player, failure);
            }
            try {
                AtlasPortals.payCelestialCharter(server, store, encounterId, size, player);
            } catch (RuntimeException failure) {
                LOG.error("The Charter meteor {} dropped for {} could not be paid", encounterId, player, failure);
            }
            try {
                CharterMaterials.payCelestial(server, store, encounterId, size, player);
            } catch (RuntimeException failure) {
                LOG.error("The Charter materials meteor {} dropped for {} could not be paid", encounterId, player, failure);
            }
        });
    }
}
