package dev.lvstrng.argon.module.modules.combat;

import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.utils.EncryptedString;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Team;

public final class Teams extends Module {

    private final BooleanSetting scoreboardColor = new BooleanSetting(EncryptedString.of("Scoreboard Color"), true)
            .setDescription(EncryptedString.of("Checks if the player shares the same team color"));
            
    private final BooleanSetting scoreboardName = new BooleanSetting(EncryptedString.of("Scoreboard Name"), false)
            .setDescription(EncryptedString.of("Checks if the player is in the same scoreboard team"));
            
    private final BooleanSetting clanTags = new BooleanSetting(EncryptedString.of("Clan Tags"), false)
            .setDescription(EncryptedString.of("Checks if the player shares the same clan tag [Clan]"));

    public Teams() {
        super(EncryptedString.of("Teams"),
                EncryptedString.of("Prevents combat modules from attacking teammates"),
                -1,
                Category.COMBAT);
        addSettings(scoreboardColor, scoreboardName, clanTags);
    }

    public static boolean isTeammate(Entity entity) {
        if (!(entity instanceof PlayerEntity target)) return false;
        
        Teams teamsModule = (Teams) TitansClient.INSTANCE.getModuleManager().getModuleByName("Teams");
        if (teamsModule == null || !teamsModule.isEnabled() || TitansClient.mc.player == null) {
            return false;
        }

        // 1. Scoreboard Color Match
        if (teamsModule.scoreboardColor.getValue()) {
            if (TitansClient.mc.player.getTeamColorValue() == target.getTeamColorValue()) {
                return true;
            }
        }

        // 2. Scoreboard Team Name Match
        if (teamsModule.scoreboardName.getValue()) {
            Team myTeam = TitansClient.mc.player.getScoreboardTeam();
            Team targetTeam = target.getScoreboardTeam();

            if (myTeam != null && targetTeam != null && myTeam.isEqual(targetTeam)) {
                return true;
            }
        }

        // 3. Clan Tag Match (Assumes format [Tag] PlayerName)
        if (teamsModule.clanTags.getValue()) {
            String myName = TitansClient.mc.player.getName().getString();
            String targetName = target.getName().getString();

            if (myName.contains("[") && myName.contains("]")) {
                String myTag = myName.substring(myName.indexOf("["), myName.indexOf("]") + 1);
                if (targetName.startsWith(myTag) || targetName.contains(myTag)) {
                    return true;
                }
            }
        }

        return false;
    }
}
