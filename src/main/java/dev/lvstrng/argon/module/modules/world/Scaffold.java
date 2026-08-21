package dev.lvstrng.argon.module.modules.world;

import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.utils.EncryptedString;

public final class Scaffold extends Module {

    // Rotations
    private final BooleanSetting modeNew = new BooleanSetting(EncryptedString.of("ModeNew"), false);
    private final NumberSetting aimSpeed = new NumberSetting(EncryptedString.of("AimSpeed"), 0, 100, 50, 1);
    private final MinMaxSetting yawSpeed = new MinMaxSetting(EncryptedString.of("YawSpeed"), 0, 180, 30, 50, 1);
    private final MinMaxSetting pitchSpeed = new MinMaxSetting(EncryptedString.of("PitchSpeed"), 0, 180, 30, 50, 1);
    private final MinMaxSetting yawAccel = new MinMaxSetting(EncryptedString.of("YawAcceleration"), 1, 180, 7, 15, 1);
    private final MinMaxSetting pitchAccel = new MinMaxSetting(EncryptedString.of("PitchAcceleration"), 1, 180, 7, 15, 1);
    private final BooleanSetting customBlockClutchRotationSpeeds = new BooleanSetting(EncryptedString.of("CustomBlockClutchRotationSpeeds"), false);
    private final MinMaxSetting keepRotations = new MinMaxSetting(EncryptedString.of("KeepRotationsAfterModuleDisable"), 0, 20, 3, 5, 1);

    // Rotation Randomization
    private final BooleanSetting randomizePitch = new BooleanSetting(EncryptedString.of("RandomizePitch"), false);
    private final NumberSetting pitchChanceYaw = new NumberSetting(EncryptedString.of("RandomizePitchChanceWhileYawRotation"), 0, 100, 100, 1);
    private final NumberSetting pitchChanceBlock = new NumberSetting(EncryptedString.of("RandomizePitchChanceOnBlock"), 0, 100, 100, 1);
    private final NumberSetting pitchChanceAir = new NumberSetting(EncryptedString.of("RandomizePitchChanceInAir"), 0, 100, 100, 1);
    private final BooleanSetting otherPitchRand = new BooleanSetting(EncryptedString.of("OtherPitchRandomization"), false);
    private final MinMaxSetting randomizePitchVal = new MinMaxSetting(EncryptedString.of("RandomizePitchVal"), -10, 10, -1, 1, 1);
    private final MinMaxSetting randomizePitchInterval = new MinMaxSetting(EncryptedString.of("RandomizePitchInterval"), 0, 20, 2, 4, 1);

    private final BooleanSetting randomizeYaw = new BooleanSetting(EncryptedString.of("RandomizeYaw"), false);
    private final NumberSetting yawChancePitch = new NumberSetting(EncryptedString.of("RandomizeYawChanceWhilePitchRotation"), 0, 100, 100, 1);
    private final NumberSetting yawChanceBlock = new NumberSetting(EncryptedString.of("RandomizeYawChanceOnBlock"), 0, 100, 100, 1);
    private final NumberSetting yawChanceAir = new NumberSetting(EncryptedString.of("RandomizeYawChanceOnAir"), 0, 100, 100, 1);
    private final BooleanSetting otherYawRand = new BooleanSetting(EncryptedString.of("OtherYawRandomization"), false);
    private final MinMaxSetting randomizeYawVal = new MinMaxSetting(EncryptedString.of("RandomizeYawVal"), -10, 10, -1, 1, 1);
    private final MinMaxSetting randomizeYawInterval = new MinMaxSetting(EncryptedString.of("RandomizeYawInterval"), 0, 20, 2, 4, 1);

    // Static Pitch
    private final BooleanSetting staticPitch = new BooleanSetting(EncryptedString.of("StaticPitch"), false);
    private final BooleanSetting staticPitchAtJump = new BooleanSetting(EncryptedString.of("StaticPitchAtJump"), false);
    private final BooleanSetting staticPitchRandomizeOnlyAtStart = new BooleanSetting(EncryptedString.of("StaticPitchRandomizeOnlyAtStart"), false);
    private final BooleanSetting ignoreStaticPitchForBlockClutches = new BooleanSetting(EncryptedString.of("IgnoreStaticPitchForBlockClutches"), false);
    private final MinMaxSetting staticPitchFwd = new MinMaxSetting(EncryptedString.of("StaticPitch (Forward)"), 0, 90, 80, 80, 1);
    private final BooleanSetting staticPitchDiagonal = new BooleanSetting(EncryptedString.of("StaticPitchDiagonal (Toggle)"), false);
    private final MinMaxSetting staticPitchDiagVal = new MinMaxSetting(EncryptedString.of("StaticPitchDiagonal (Value)"), 0, 90, 80, 80, 1);
    private final BooleanSetting minimalMouseMovement = new BooleanSetting(EncryptedString.of("MinimalMouseMovement"), false);

    // Other Rotation Options
    private final BooleanSetting reduceYawRotation = new BooleanSetting(EncryptedString.of("ReduceYawRotation"), false);
    private final BooleanSetting strictYaw = new BooleanSetting(EncryptedString.of("StrictYaw"), false);
    private final MinMaxSetting strictYawIncorrectFactor = new MinMaxSetting(EncryptedString.of("StrictYawIncorrectFactor"), 0, 6, 1.5, 3, 1);
    private final MinMaxSetting startDelayAfterDirectionChange = new MinMaxSetting(EncryptedString.of("StartDelayAfterDirectionChange"), 0, 20, 0, 0, 1);
    private final BooleanSetting ignoreStartDelayAfterDirectionChangeAtBlockClutch = new BooleanSetting(EncryptedString.of("IgnoreStartDelayAfterDirectionChangeAtBlockClutch"), false);
    private final BooleanSetting changeDirectionOnlyIfBlockUnderYou = new BooleanSetting(EncryptedString.of("ChangeDirectionOnlyIfBlockUnderYou"), false);
    private final BooleanSetting rotateWithMovement = new BooleanSetting(EncryptedString.of("RotateWithMovement"), true);
    private final BooleanSetting rotateWithMovementOnlyOrthogonal = new BooleanSetting(EncryptedString.of("RotateWithMovementOnlyOrthogonal"), false);
    private final BooleanSetting improve = new BooleanSetting(EncryptedString.of("Improve"), true);
    private final BooleanSetting improveOnlyAtClutch = new BooleanSetting(EncryptedString.of("ImproveOnlyAtClutch"), false);
    private final BooleanSetting extraBlockSearch = new BooleanSetting(EncryptedString.of("ExtraBlockSearch"), true);
    private final BooleanSetting extraBlockSearchOnlyAtClutch = new BooleanSetting(EncryptedString.of("ExtraBlockSearchOnlyAtClutch"), false);
    private final BooleanSetting startAtEdge = new BooleanSetting(EncryptedString.of("StartAtEdge"), false);
    private final MinMaxSetting startAtEdgeDelay = new MinMaxSetting(EncryptedString.of("StartAtEdgeDelay"), 0, 10, 2, 4, 1);
    private final BooleanSetting ignoreStartAtEdgeAtBlockClutch = new BooleanSetting(EncryptedString.of("IgnoreStartAtEdgeAtBlockClutch"), false);
    private final BooleanSetting edgeRotateCheck = new BooleanSetting(EncryptedString.of("EdgeRotateCheck"), false);
    private final BooleanSetting edgePlaceCheck = new BooleanSetting(EncryptedString.of("EdgePlaceCheck"), false);
    private final ModeSetting<FlickMode> flickMode = new ModeSetting<>(EncryptedString.of("FlickMode"), FlickMode.None, FlickMode.class);
    private final BooleanSetting flickUserStrafeSettingForForwardLooking = new BooleanSetting(EncryptedString.of("FlickUserStrafeSettingForForwardLooking"), false);
    private final BooleanSetting otherRotation = new BooleanSetting(EncryptedString.of("OtherRotation"), true);
    private final BooleanSetting recycleRotation = new BooleanSetting(EncryptedString.of("RecycleRotation"), false);
    
    // AntiCheat settings
    private final BooleanSetting intave = new BooleanSetting(EncryptedString.of("Intave"), true);
    private final BooleanSetting intaveSafe = new BooleanSetting(EncryptedString.of("IntaveSafe"), true);
    private final BooleanSetting intaveFast = new BooleanSetting(EncryptedString.of("IntaveFast"), false);
    
    private final ModeSetting<PitchSelection> pitchSelection = new ModeSetting<>(EncryptedString.of("PitchSelection"), PitchSelection.Nearest, PitchSelection.class);
    private final NumberSetting maxPitchCorrection = new NumberSetting(EncryptedString.of("MaxPitchCorrection"), 0, 180, 180, 1);
    private final NumberSetting maxPitchCorrectionAtBlockClutch = new NumberSetting(EncryptedString.of("MaxPitchCorrectionAtBlockClutch"), 0, 180, 180, 1);
    
    // Expand
    private final BooleanSetting expand = new BooleanSetting(EncryptedString.of("Expand"), false);
    private final NumberSetting expandLength = new NumberSetting(EncryptedString.of("ExpandLength"), 1, 10, 1, 1);

    // Strafe
    private final BooleanSetting strafe = new BooleanSetting(EncryptedString.of("Strafe"), false);
    private final BooleanSetting strafeOnlyWhileJump = new BooleanSetting(EncryptedString.of("StrafeOnlyWhileJump"), false);
    private final MinMaxSetting strafeDegree = new MinMaxSetting(EncryptedString.of("StrafeDegree"), 1, 50, 40, 45, 1);
    private final MinMaxSetting strafeWidth = new MinMaxSetting(EncryptedString.of("StrafeWidth"), 0, 0.4, 0.35, 0.39, 1);
    private final BooleanSetting correctRotationWhileBuilding = new BooleanSetting(EncryptedString.of("CorrectRotationWhileBuilding"), true);
    private final BooleanSetting correctStrafeWithKeyBinds = new BooleanSetting(EncryptedString.of("CorrectStrafeWithKeyBinds"), true);
    private final BooleanSetting correctStrafeWithKeyBindsCage = new BooleanSetting(EncryptedString.of("CorrectStrafeWithKeyBindsCage"), false);
    private final MinMaxSetting correctStrafeWithKeyBindsWidth = new MinMaxSetting(EncryptedString.of("CorrectStrafeWithKeyBindsWidth"), -0.3, 0.3, -0.05, 0.05, 1);
    private final MinMaxSetting correctStrafeWithKeyBindsDuration = new MinMaxSetting(EncryptedString.of("CorrectStrafeWithKeyBindsDuration"), 1, 5, 1, 3, 1);
    private final MinMaxSetting correctStrafeWithKeyBindsMiddle = new MinMaxSetting(EncryptedString.of("CorrectStrafeWithKeyBindsMiddle"), 0.2, 0.8, 0.5, 0.5, 1);
    private final MinMaxSetting correctStrafeWithKeyBindsMiddleExclusion = new MinMaxSetting(EncryptedString.of("CorrectStrafeWithKeyBindsMiddleExclusion"), 0.2, 0.8, 0, 0, 1);
    private final MinMaxSetting delayToRecalculateMiddle = new MinMaxSetting(EncryptedString.of("DelayToRecalculateMiddle"), 0, 40, 15, 30, 1);

    // Clicking
    private final BooleanSetting noSwing = new BooleanSetting(EncryptedString.of("NoSwing"), false);
    private final BooleanSetting serverSideNoSwing = new BooleanSetting(EncryptedString.of("ServerSideNoSwing"), false);
    private final MinMaxSetting cps = new MinMaxSetting(EncryptedString.of("CPS"), 0, 40, 10, 20, 1);
    private final ModeSetting<DCPSMode> dcpsMode = new ModeSetting<>(EncryptedString.of("DCPSMode"), DCPSMode.External, DCPSMode.class);
    private final MinMaxSetting dcps = new MinMaxSetting(EncryptedString.of("DCPS"), 0, 20, 2, 4, 1);
    private final BooleanSetting forcePlaceIfYouWouldFallDown = new BooleanSetting(EncryptedString.of("ForcePlaceIfYouWouldFallDown"), true);
    private final BooleanSetting alwaysPlaceWhenPossible = new BooleanSetting(EncryptedString.of("AlwaysPlaceWhenPossible"), true);
    private final BooleanSetting clickPause = new BooleanSetting(EncryptedString.of("ClickPause"), false);
    private final BooleanSetting delayClick = new BooleanSetting(EncryptedString.of("DelayClick"), false);
    private final BooleanSetting oneClick = new BooleanSetting(EncryptedString.of("OneClick"), false);
    private final BooleanSetting stopClickingAtSneakingOnGround = new BooleanSetting(EncryptedString.of("StopClickingAtSneakingOnGround"), false);
    private final NumberSetting maxYawRotationDeltaToPlaceBlocks = new NumberSetting(EncryptedString.of("MaxYawRotationDeltaToPlaceBlocks"), 0, 180, 180, 1);
    private final NumberSetting maxPitchRotationDeltaToPlaceBlocks = new NumberSetting(EncryptedString.of("MaxPitchRotationDeltaToPlaceBlocks"), 0, 180, 180, 1);
    private final NumberSetting maxYawRotationDeltaToPlaceBlocksAtBlockClutch = new NumberSetting(EncryptedString.of("MaxYawRotationDeltaToPlaceBlocksAtBlockClutch"), 0, 180, 180, 1);
    private final NumberSetting maxPitchRotationDeltaToPlaceBlocksAtBlockClutch = new NumberSetting(EncryptedString.of("MaxPitchRotationDeltaToPlaceBlocksAtBlockClutch"), 0, 180, 180, 1);

    // Movement
    private final BooleanSetting removeSneakStop = new BooleanSetting(EncryptedString.of("RemoveSneakStop"), false);
    private final ModeSetting<ADHSMode> adhsMode = new ModeSetting<>(EncryptedString.of("ADHSMode"), ADHSMode.None, ADHSMode.class);
    private final ModeSetting<MoveFix> moveFix = new ModeSetting<>(EncryptedString.of("MoveFix"), MoveFix.Default, MoveFix.class);
    private final BooleanSetting moveFixIntave = new BooleanSetting(EncryptedString.of("MoveFixIntave"), true);
    private final ModeSetting<SprintMode> sprintMode = new ModeSetting<>(EncryptedString.of("SprintMode"), SprintMode.None, SprintMode.class);
    private final BooleanSetting jumpSprint = new BooleanSetting(EncryptedString.of("JumpSprint"), false);
    private final BooleanSetting hover = new BooleanSetting(EncryptedString.of("Hover"), false);
    private final BooleanSetting stopAtStart = new BooleanSetting(EncryptedString.of("StopAtStart"), false);
    private final BooleanSetting safeWalkNoBlocks = new BooleanSetting(EncryptedString.of("SafeWalkNoBlocks"), true);
    private final BooleanSetting sneakNoBlocks = new BooleanSetting(EncryptedString.of("SneakNoBlocks"), true);
    private final BooleanSetting stopNoBlocks = new BooleanSetting(EncryptedString.of("StopNoBlocks"), false);
    private final BooleanSetting reduceVelocity = new BooleanSetting(EncryptedString.of("ReduceVelocity"), false);
    private final BooleanSetting ignoreSpeedMotion = new BooleanSetting(EncryptedString.of("IgnoreSpeedMotion"), false);
    private final BooleanSetting sneakAtRotation = new BooleanSetting(EncryptedString.of("SneakAtRotation"), false);
    private final BooleanSetting stopAtRotation = new BooleanSetting(EncryptedString.of("StopAtRotation"), false);

    // Sneaking
    private final BooleanSetting sneak = new BooleanSetting(EncryptedString.of("Sneak"), false);
    private final BooleanSetting timeJumpForOneStackForward = new BooleanSetting(EncryptedString.of("TimeJumpForOneStackForward"), false);
    private final BooleanSetting oneStackForward = new BooleanSetting(EncryptedString.of("OneStackForward"), false);
    private final BooleanSetting oneStackDiagonal = new BooleanSetting(EncryptedString.of("OneStackDiagonal"), false);
    private final MinMaxSetting sneakTicks = new MinMaxSetting(EncryptedString.of("SneakTicks"), 0, 10, 1, 2, 1);
    private final MinMaxSetting startSneakDistToBlock = new MinMaxSetting(EncryptedString.of("StartSneakDistToBlock"), -0.2, 0.5, 0.05, 0.2, 1);
    private final MinMaxSetting sneakBlocksForward = new MinMaxSetting(EncryptedString.of("SneakBlocksForward"), 0, 15, 1, 2, 1);
    private final MinMaxSetting sneakBlocksDiagonal = new MinMaxSetting(EncryptedString.of("SneakBlocksDiagonal"), 0, 15, 1, 2, 1);
    private final NumberSetting sneakSlowDown = new NumberSetting(EncryptedString.of("SneakSlowDown"), 0.3, 1.0, 0.3, 0.05);
    private final BooleanSetting earlySneakCalculation = new BooleanSetting(EncryptedString.of("EarlySneakCalculation"), true);
    private final BooleanSetting earlySneakCalculationOnlyAtSpeedEffect = new BooleanSetting(EncryptedString.of("EarlySneakCalculationOnlyAtSpeedEffect"), true);

    // GodBridging
    private final BooleanSetting godBridge = new BooleanSetting(EncryptedString.of("GodBridge"), false);
    private final BooleanSetting disableGodbridgeSafetyFeature = new BooleanSetting(EncryptedString.of("DisableGodbridgeSafetyFeature"), false);
    private final MinMaxSetting resetGodBridgeAfterXJumps = new MinMaxSetting(EncryptedString.of("ResetGodBridgeAfterXJumps"), 0, 12, 7, 8, 1);
    private final MinMaxSetting jumpAfterXBlocksGod = new MinMaxSetting(EncryptedString.of("JumpAfterXBlocks (GodBridge)"), 0, 9, 8, 8, 1);
    private final MinMaxSetting jumpDelayAfterPlace = new MinMaxSetting(EncryptedString.of("JumpDelayAfterPlace"), 0, 1, 0, 0, 1);
    private final MinMaxSetting startDelayGodBridge = new MinMaxSetting(EncryptedString.of("StartDelay (GodBridge)"), 8, 20, 10, 13, 1);

    // MoonWalking
    private final BooleanSetting moonWalk = new BooleanSetting(EncryptedString.of("MoonWalk"), true);
    private final BooleanSetting moonWalkOnlyOnGround = new BooleanSetting(EncryptedString.of("OnlyOnGround"), false);
    private final MinMaxSetting moonWalkWideness = new MinMaxSetting(EncryptedString.of("MoonWalkWideness"), 0, 0.3, 0.05, 0.1, 1);
    private final MinMaxSetting moonWalkStartDistToBlock = new MinMaxSetting(EncryptedString.of("MoonWalkStartDistToBlock"), -0.2, 0.5, 0.05, 0.2, 1);
    private final MinMaxSetting moonWalkMiddle = new MinMaxSetting(EncryptedString.of("MoonWalkMiddle"), 0.2, 0.8, 0.5, 0.5, 1);
    private final MinMaxSetting delayToRecalculateMiddleMoonWalk = new MinMaxSetting(EncryptedString.of("DelayToRecalculateMiddle (MoonWalk)"), 0, 40, 15, 30, 1);
    private final MinMaxSetting postPlacementStrafeTicks = new MinMaxSetting(EncryptedString.of("PostPlacementStrafeTicks"), 0, 8, 0, 0, 1);
    private final MinMaxSetting minMoonwalkTicks = new MinMaxSetting(EncryptedString.of("MinMoonwalkTicks"), 0, 10, 0, 0, 1);
    private final MinMaxSetting directionChangeDelay = new MinMaxSetting(EncryptedString.of("DirectionChangeDelay"), 0, 3, 0, 0, 1);

    // SameY / SameYBlock
    private final BooleanSetting sameYBlock = new BooleanSetting(EncryptedString.of("SameYBlock"), false);
    private final BooleanSetting stopMovementAfterJump = new BooleanSetting(EncryptedString.of("StopMovementAfterJump"), true);
    private final BooleanSetting sameY = new BooleanSetting(EncryptedString.of("SameY"), false);
    private final BooleanSetting autoJump = new BooleanSetting(EncryptedString.of("AutoJump"), false);
    private final BooleanSetting intaveFast2 = new BooleanSetting(EncryptedString.of("IntaveFast2"), true);
    private final BooleanSetting tellyBridge = new BooleanSetting(EncryptedString.of("TellyBridge"), false);

    // SafeWalk
    private final BooleanSetting safeWalk = new BooleanSetting(EncryptedString.of("SafeWalk"), false);
    private final BooleanSetting safeWalkAir = new BooleanSetting(EncryptedString.of("SafeWalkAir"), false);
    private final BooleanSetting safeWalkOnlyDiagonal = new BooleanSetting(EncryptedString.of("SafeWalkOnlyDiagonal"), false);

    // Jump
    private final BooleanSetting jump = new BooleanSetting(EncryptedString.of("Jump"), false);
    private final BooleanSetting jumpOnlyWhileSpacePressed = new BooleanSetting(EncryptedString.of("JumpOnlyWhileSpacePressed"), false);
    private final MinMaxSetting jumpAfterXBlocksForward = new MinMaxSetting(EncryptedString.of("JumpAfterXBlocksForward"), 0, 10, 6, 6, 1);
    private final MinMaxSetting jumpAfterXBlocksDiagonal = new MinMaxSetting(EncryptedString.of("JumpAfterXBlocksDiagonal"), 0, 10, 6, 6, 1);

    // Timer / Motion
    private final NumberSetting timer = new NumberSetting(EncryptedString.of("Timer"), 0.1, 4.0, 1.0, 0.1);
    private final BooleanSetting timerDrop = new BooleanSetting(EncryptedString.of("TimerDrop"), false);
    private final MinMaxSetting timerSpeed = new MinMaxSetting(EncryptedString.of("TimerSpeed"), 0, 50, 0.1, 50, 1);
    private final MinMaxSetting motionMultiplierAirForward = new MinMaxSetting(EncryptedString.of("MotionMultiplierAirForward"), 0.1, 2, 1, 1, 1);
    private final MinMaxSetting motionMultiplierAirStrafe = new MinMaxSetting(EncryptedString.of("MotionMultiplierAirStrafe"), 0.1, 2, 1, 1, 1);
    private final MinMaxSetting motionMultiplierGroundForward = new MinMaxSetting(EncryptedString.of("MotionMultiplierGroundForward"), 0.1, 2, 1, 1, 1);
    private final MinMaxSetting motionMultiplierGroundStrafe = new MinMaxSetting(EncryptedString.of("MotionMultiplierGroundStrafe"), 0.1, 2, 1, 1, 1);

    // Miscellaneous
    private final ModeSetting<TowerMode> towerMode = new ModeSetting<>(EncryptedString.of("TowerMode"), TowerMode.Legit, TowerMode.class);
    private final BooleanSetting towerWhileMoving = new BooleanSetting(EncryptedString.of("TowerWhileMoving"), false);
    private final NumberSetting constantMotion = new NumberSetting(EncryptedString.of("ConstantMotion"), 0.01, 0.4, 0.3, 0.01);
    private final NumberSetting jumpMotion = new NumberSetting(EncryptedString.of("JumpMotion"), 0.37, 1.0, 0.5, 0.01);
    
    private final ModeSetting<SilentMode> silentMode = new ModeSetting<>(EncryptedString.of("SilentMode"), SilentMode.Default, SilentMode.class);
    private final BooleanSetting useBiggestStackSilent = new BooleanSetting(EncryptedString.of("UseBiggestStackSilent"), false);
    private final MinMaxSetting silentStartDelay = new MinMaxSetting(EncryptedString.of("SilentStartDelay"), 0, 10, 0, 0, 1);
    private final MinMaxSetting silentSwitchDelay = new MinMaxSetting(EncryptedString.of("SilentSwitchDelay"), 0, 10, 0, 0, 1);
    private final MinMaxSetting stackCountToStartSwitchProcess = new MinMaxSetting(EncryptedString.of("StackCountToStartSwitchProcess"), 0, 5, 0, 0, 1);
    private final MinMaxSetting backSwitchTickDelay = new MinMaxSetting(EncryptedString.of("BackSwitchTickDelay"), 0, 40, 5, 10, 1);
    private final BooleanSetting dynamicBackSwitchTickDelay = new BooleanSetting(EncryptedString.of("DynamicBackSwitchTickDelay"), true);

    // Visuals
    private final BooleanSetting thirdPersonMode = new BooleanSetting(EncryptedString.of("ThirdPersonMode"), false);
    private final BooleanSetting hideSneakAnimation = new BooleanSetting(EncryptedString.of("HideSneakAnimation"), false);
    private final BooleanSetting blockCount = new BooleanSetting(EncryptedString.of("BlockCount"), true);
    private final NumberSetting blockCountX = new NumberSetting(EncryptedString.of("X"), 0, 100, 50, 1);
    private final NumberSetting blockCountY = new NumberSetting(EncryptedString.of("Y"), 0, 100, 53, 1);
    private final NumberSetting blockCountScale = new NumberSetting(EncryptedString.of("Scale"), 1, 4, 2, 1);
    private final BooleanSetting blockCountBackground = new BooleanSetting(EncryptedString.of("BackGround"), true);
    private final NumberSetting blockCountRoundFactor = new NumberSetting(EncryptedString.of("RoundFactor"), 0, 11, 5, 1);
    
    private final BooleanSetting esp = new BooleanSetting(EncryptedString.of("ESP"), true);

    public enum FlickMode { None, Simple, Jump }
    public enum PitchSelection { Nearest, Furthest, Highest, Lowest, Mid, Random }
    public enum DCPSMode { Internal, External }
    public enum ADHSMode { None, ADS, ADHS }
    public enum MoveFix { None, Default, Advanced }
    public enum SprintMode { None, Legit, AllDirection, AllDirectionMotion }
    public enum TowerMode { Legit, Intave1, Intave2, NCP, NCPFast, Verus, ConstantMotion, Jump }
    public enum SilentMode { None, Legit, Default, Exploit }

    public Scaffold() {
        super(EncryptedString.of("Scaffold"),
                EncryptedString.of("Automatically places blocks beneath your feet"),
                -1,
                Category.WORLD);

        addSettings(
            modeNew, aimSpeed, yawSpeed, pitchSpeed, yawAccel, pitchAccel, customBlockClutchRotationSpeeds, keepRotations,
            randomizePitch, pitchChanceYaw, pitchChanceBlock, pitchChanceAir, otherPitchRand, randomizePitchVal, randomizePitchInterval,
            randomizeYaw, yawChancePitch, yawChanceBlock, yawChanceAir, otherYawRand, randomizeYawVal, randomizeYawInterval,
            staticPitch, staticPitchAtJump, staticPitchRandomizeOnlyAtStart, ignoreStaticPitchForBlockClutches, staticPitchFwd,
            staticPitchDiagonal, staticPitchDiagVal, minimalMouseMovement,
            reduceYawRotation, strictYaw, strictYawIncorrectFactor, startDelayAfterDirectionChange, ignoreStartDelayAfterDirectionChangeAtBlockClutch,
            changeDirectionOnlyIfBlockUnderYou, rotateWithMovement, rotateWithMovementOnlyOrthogonal, improve, improveOnlyAtClutch,
            extraBlockSearch, extraBlockSearchOnlyAtClutch, startAtEdge, startAtEdgeDelay, ignoreStartAtEdgeAtBlockClutch,
            edgeRotateCheck, edgePlaceCheck, flickMode, flickUserStrafeSettingForForwardLooking, otherRotation, recycleRotation,
            intave, intaveSafe, intaveFast, pitchSelection, maxPitchCorrection, maxPitchCorrectionAtBlockClutch,
            expand, expandLength,
            strafe, strafeOnlyWhileJump, strafeDegree, strafeWidth, correctRotationWhileBuilding, correctStrafeWithKeyBinds,
            correctStrafeWithKeyBindsCage, correctStrafeWithKeyBindsWidth, correctStrafeWithKeyBindsDuration, correctStrafeWithKeyBindsMiddle,
            correctStrafeWithKeyBindsMiddleExclusion, delayToRecalculateMiddle,
            noSwing, serverSideNoSwing, cps, dcpsMode, dcps, forcePlaceIfYouWouldFallDown, alwaysPlaceWhenPossible, clickPause,
            delayClick, oneClick, stopClickingAtSneakingOnGround, maxYawRotationDeltaToPlaceBlocks, maxPitchRotationDeltaToPlaceBlocks,
            maxYawRotationDeltaToPlaceBlocksAtBlockClutch, maxPitchRotationDeltaToPlaceBlocksAtBlockClutch,
            removeSneakStop, adhsMode, moveFix, moveFixIntave, sprintMode, jumpSprint, hover, stopAtStart, safeWalkNoBlocks,
            sneakNoBlocks, stopNoBlocks, reduceVelocity, ignoreSpeedMotion, sneakAtRotation, stopAtRotation,
            sneak, timeJumpForOneStackForward, oneStackForward, oneStackDiagonal, sneakTicks, startSneakDistToBlock,
            sneakBlocksForward, sneakBlocksDiagonal, sneakSlowDown, earlySneakCalculation, earlySneakCalculationOnlyAtSpeedEffect,
            godBridge, disableGodbridgeSafetyFeature, resetGodBridgeAfterXJumps, jumpAfterXBlocksGod, jumpDelayAfterPlace, startDelayGodBridge,
            moonWalk, moonWalkOnlyOnGround, moonWalkWideness, moonWalkStartDistToBlock, moonWalkMiddle, delayToRecalculateMiddleMoonWalk,
            postPlacementStrafeTicks, minMoonwalkTicks, directionChangeDelay,
            sameYBlock, stopMovementAfterJump, sameY, autoJump, intaveFast2, tellyBridge,
            safeWalk, safeWalkAir, safeWalkOnlyDiagonal,
            jump, jumpOnlyWhileSpacePressed, jumpAfterXBlocksForward, jumpAfterXBlocksDiagonal,
            timer, timerDrop, timerSpeed, motionMultiplierAirForward, motionMultiplierAirStrafe, motionMultiplierGroundForward, motionMultiplierGroundStrafe,
            towerMode, towerWhileMoving, constantMotion, jumpMotion, silentMode, useBiggestStackSilent, silentStartDelay, silentSwitchDelay,
            stackCountToStartSwitchProcess, backSwitchTickDelay, dynamicBackSwitchTickDelay,
            thirdPersonMode, hideSneakAnimation, blockCount, blockCountX, blockCountY, blockCountScale, blockCountBackground, blockCountRoundFactor,
            esp
        );
    }
}
