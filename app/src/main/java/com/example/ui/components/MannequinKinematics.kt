package com.example.ui.components

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import com.example.ui.screens.WorkoutExercise
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ExerciseAnimType {
    BENCH_PRESS,
    OVERHEAD_PRESS,
    LATERAL_RAISE,
    PUSH_UP,
    PIKE_PUSH_UP,
    PULL_DOWN_UP,
    BENT_ROW,
    BICEP_CURL,
    TRICEP_EXT_DIP,
    PRONE_FLOOR_PULL,
    SQUAT,
    HINGE_DEADLIFT,
    LUNGE_STEP,
    FLOOR_CORE_SUPINE,
    PLANK_CRAWL_CLIMBER,
    BURPEE_CARDIO
}

enum class MuscleZone(val displayLabel: String) {
    CHEST("CHEST & PECS"),
    SHOULDERS("DELTS & SHOULDERS"),
    BACK("LATS & UPPER BACK"),
    BICEPS("BICEPS & FOREARMS"),
    TRICEPS("TRICEPS"),
    ABS("CORE & ABS"),
    LEGS("QUADS · GLUTES · HAMSTRINGS"),
    FULL_BODY("FULL-BODY ATHLETIC ENGINE")
}

enum class EquipmentProp {
    FLOOR_MAT,
    BENCH_BARBELL,
    BARBELL_FREE,
    DUMBBELLS,
    OVERHEAD_BAR,
    CABLE_PULL,
    DIP_BARS,
    KETTLEBELL
}

@Immutable
data class ExerciseDemoProfile(
    val animType: ExerciseAnimType,
    val muscleZone: MuscleZone,
    val prop: EquipmentProp,
    val steps: List<String>,
    val breathingTip: String
)

@Immutable
data class MannequinPose(
    val head: Offset,
    val neck: Offset,
    val chest: Offset,
    val pelvis: Offset,
    val lShoulder: Offset,
    val rShoulder: Offset,
    val lElbow: Offset,
    val rElbow: Offset,
    val lWrist: Offset,
    val rWrist: Offset,
    val lHip: Offset,
    val rHip: Offset,
    val lKnee: Offset,
    val rKnee: Offset,
    val lAnkle: Offset,
    val rAnkle: Offset,
    val isSideView: Boolean,
    val contractionIntensity: Float,
    val phaseLabel: String,
    val floorY: Float = 0.84f
)

/**
 * Resolves any exercise in the Gym or Home roster to its accurate biomechanical animation rig,
 * target muscle heat-map zone, gym/floor equipment prop, and step-by-step execution cues.
 */
fun resolveExerciseDemo(exercise: WorkoutExercise): ExerciseDemoProfile {
    val n = exercise.name.lowercase()
    val m = exercise.targetMuscle.lowercase()
    val eq = exercise.equipmentTag.lowercase()

    val animType = when {
        "pike" in n -> ExerciseAnimType.PIKE_PUSH_UP
        "push-up" in n || "push up" in n || "planche" in n || "commando" in n -> ExerciseAnimType.PUSH_UP
        "bench" in n || "incline dumbbell press" in n || "flye" in n || "skull crusher" in n -> ExerciseAnimType.BENCH_PRESS
        "shoulder press" in n || "thruster" in n -> ExerciseAnimType.OVERHEAD_PRESS
        "lateral raise" in n -> ExerciseAnimType.LATERAL_RAISE
        "pulldown" in n || "pull-up" in n || "dead hang" in n -> ExerciseAnimType.PULL_DOWN_UP
        "row" in n || "face pull" in n || "woodchop" in n -> ExerciseAnimType.BENT_ROW
        "curl" in n || "shrug" in n -> ExerciseAnimType.BICEP_CURL
        "pushdown" in n || "dip" in n && "side plank" !in n || "tricep extension" in n -> ExerciseAnimType.TRICEP_EXT_DIP
        "superman" in n || "snow angel" in n || "y-t-w" in n || "swimmer" in n || "sliding body pull" in n || "elbow drive" in n -> ExerciseAnimType.PRONE_FLOOR_PULL
        "squat" in n || "leg press" in n || "wall sit" in n || "box jump" in n -> ExerciseAnimType.SQUAT
        "deadlift" in n || "swing" in n || "slam" in n && "rope" !in n || "farmer" in n -> ExerciseAnimType.HINGE_DEADLIFT
        "lunge" in n || "calf" in n || "skater" in n || "sled" in n || "leg curl" in n -> ExerciseAnimType.LUNGE_STEP
        "plank" in n || "climber" in n || "bear crawl" in n || "bird-dog" in n || "rollout" in n || "kneeling cable crunch" in n -> ExerciseAnimType.PLANK_CRAWL_CLIMBER
        "burpee" in n || "high knees" in n || "jumping jack" in n || "sprint" in n || "battle rope" in n -> ExerciseAnimType.BURPEE_CARDIO
        else -> ExerciseAnimType.FLOOR_CORE_SUPINE
    }

    val muscleZone = when {
        "chest" in m || "pec" in m -> MuscleZone.CHEST
        "delt" in m || "shoulder" in m -> MuscleZone.SHOULDERS
        "lat" in m || "back" in m || "trap" in m || "scapula" in m -> MuscleZone.BACK
        "bicep" in m || "forearm" in m || "brachialis" in m -> MuscleZone.BICEPS
        "tricep" in m -> MuscleZone.TRICEPS
        "ab" in m || "core" in m || "oblique" in m || "trunk" in m -> MuscleZone.ABS
        "quad" in m || "glute" in m || "hamstring" in m || "calf" in m || "calves" in m || "leg" in m || "thigh" in m -> MuscleZone.LEGS
        else -> MuscleZone.FULL_BODY
    }

    val prop = when {
        "floor" in eq -> EquipmentProp.FLOOR_MAT
        "bench" in eq && ("barbell" in eq || "ez-bar" in eq) -> EquipmentProp.BENCH_BARBELL
        "barbell" in eq || "squat rack" in eq || "ez-bar" in eq -> EquipmentProp.BARBELL_FREE
        "pull-up" in eq -> EquipmentProp.OVERHEAD_BAR
        "dip" in eq -> EquipmentProp.DIP_BARS
        "cable" in eq -> EquipmentProp.CABLE_PULL
        "kettlebell" in eq || "slam ball" in eq -> EquipmentProp.KETTLEBELL
        "dumbbell" in eq || "db" in eq -> EquipmentProp.DUMBBELLS
        else -> EquipmentProp.FLOOR_MAT
    }

    val steps = listOf(
        "Setup: ${setupStepFor(animType, exercise.equipmentTag)}",
        "Execution: ${exercise.cue}",
        "Tempo & Control: Perform ${exercise.setsReps} with controlled lowering and strong peak contraction, then rest ${exercise.restLabel}."
    )

    val breathing = when (animType) {
        ExerciseAnimType.PLANK_CRAWL_CLIMBER, ExerciseAnimType.FLOOR_CORE_SUPINE ->
            "Keep steady braced breaths through your nose and mouth—never hold your breath while squeezing your core."
        ExerciseAnimType.BURPEE_CARDIO ->
            "Rhythmic athletic breathing: exhale sharply on every explosive drive or jump."
        else ->
            "Inhale deeply during the lowering / stretching phase, and exhale forcefully as you drive through the hardest part of the rep."
    }

    return ExerciseDemoProfile(
        animType = animType,
        muscleZone = muscleZone,
        prop = prop,
        steps = steps,
        breathingTip = breathing
    )
}

private fun setupStepFor(type: ExerciseAnimType, equipment: String): String = when (type) {
    ExerciseAnimType.BENCH_PRESS -> "Lie firmly on the bench ($equipment), plant feet flat, and lock shoulder blades down and back."
    ExerciseAnimType.OVERHEAD_PRESS -> "Sit or stand tall with core braced and weights racked cleanly at shoulder level."
    ExerciseAnimType.LATERAL_RAISE -> "Stand tall with soft knees, chest proud, and hands resting at your sides."
    ExerciseAnimType.PUSH_UP -> "Plant hands directly beneath shoulders on the floor with glutes and abs locked in a straight line."
    ExerciseAnimType.PIKE_PUSH_UP -> "Set hands shoulder-width on the floor and pike your hips high into an inverted V."
    ExerciseAnimType.PULL_DOWN_UP -> "Take a firm grip slightly wider than shoulder width and depress your shoulder blades first."
    ExerciseAnimType.BENT_ROW -> "Hinge hips back with a flat neutral spine and pull shoulders away from your ears."
    ExerciseAnimType.BICEP_CURL -> "Pin elbows tightly against your ribcage with wrists neutral and chest upright."
    ExerciseAnimType.TRICEP_EXT_DIP -> "Lock upper arms steady in position and brace your torso to isolate the triceps."
    ExerciseAnimType.PRONE_FLOOR_PULL -> "Lie face down on the floor, engage glutes lightly, and keep your neck neutral."
    ExerciseAnimType.SQUAT -> "Set feet shoulder-width apart with toes turned slightly outward and brace your core."
    ExerciseAnimType.HINGE_DEADLIFT -> "Stand tall with soft knees, brace your lats, and initiate the movement by pushing hips back."
    ExerciseAnimType.LUNGE_STEP -> "Take a balanced split stance with torso upright and weight centered through the front mid-foot."
    ExerciseAnimType.FLOOR_CORE_SUPINE -> "Lie flat on your back and press your lower spine firmly into the floor."
    ExerciseAnimType.PLANK_CRAWL_CLIMBER -> "Stack shoulders directly over hands or elbows and keep hips level from head to heel."
    ExerciseAnimType.BURPEE_CARDIO -> "Start in an athletic stance on the floor with weight light on the balls of your feet."
}

private fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun lerpPt(a: Offset, b: Offset, t: Float): Offset =
    Offset(lerpF(a.x, b.x, t), lerpF(a.y, b.y, t))

/**
 * Evaluates smooth 60/120fps mannequin joint kinematics over a normalized rep cycle [0f..1f].
 */
fun evaluateMannequinPose(animType: ExerciseAnimType, cycle: Float): MannequinPose {
    // Smooth eased wave 0 -> 1 -> 0 with slight natural pause at top/bottom
    val wave = (0.5f - 0.5f * cos(cycle * 2.0 * PI).toFloat()).coerceIn(0f, 1f)
    val altWave = sin(cycle * 2.0 * PI).toFloat()

    val phaseText = when {
        cycle < 0.14f -> "SETUP · BRACE"
        cycle < 0.45f -> "DRIVING · CONTRACT"
        cycle < 0.60f -> "PEAK SQUEEZE"
        else -> "CONTROLLED LOWER"
    }

    return when (animType) {
        ExerciseAnimType.PUSH_UP -> {
            // Side view athletic push-up on floor
            val drop = wave
            val ankle = Offset(0.20f, 0.80f)
            val knee = Offset(0.36f, lerpF(0.75f, 0.79f, drop))
            val hip = Offset(0.51f, lerpF(0.67f, 0.77f, drop))
            val shoulder = Offset(0.71f, lerpF(0.54f, 0.72f, drop))
            val chest = lerpPt(hip, shoulder, 0.66f)
            val neck = Offset(shoulder.x + 0.055f, shoulder.y - 0.035f)
            val head = Offset(neck.x + 0.055f, neck.y - 0.02f)
            val wrist = Offset(0.73f, 0.82f)
            val elbow = Offset(lerpF(0.71f, 0.61f, drop), lerpF(0.68f, 0.73f, drop))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = Offset(shoulder.x - 0.015f, shoulder.y + 0.01f),
                lElbow = elbow, rElbow = Offset(elbow.x - 0.02f, elbow.y + 0.01f),
                lWrist = wrist, rWrist = Offset(wrist.x - 0.02f, wrist.y),
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = 1f - drop * 0.7f,
                phaseLabel = if (drop > 0.55f) "LOWER CHEST TO FLOOR" else "DRIVE UP & LOCKOUT"
            )
        }

        ExerciseAnimType.PIKE_PUSH_UP -> {
            val drop = wave
            val ankle = Offset(0.24f, 0.82f)
            val knee = Offset(0.35f, 0.62f)
            val hip = Offset(0.47f, lerpF(0.38f, 0.43f, drop))
            val shoulder = Offset(lerpF(0.64f, 0.70f, drop), lerpF(0.56f, 0.70f, drop))
            val chest = lerpPt(hip, shoulder, 0.6f)
            val neck = Offset(shoulder.x + 0.04f, shoulder.y + 0.05f)
            val head = Offset(neck.x + 0.03f, neck.y + 0.05f)
            val wrist = Offset(0.68f, 0.82f)
            val elbow = Offset(lerpF(0.65f, 0.58f, drop), lerpF(0.69f, 0.72f, drop))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = 0.4f + 0.6f * (1f - drop),
                phaseLabel = if (drop > 0.5f) "LOWER HEAD FORWARD" else "PRESS THROUGH SHOULDERS"
            )
        }

        ExerciseAnimType.BENCH_PRESS -> {
            val press = wave
            val head = Offset(0.24f, 0.60f)
            val neck = Offset(0.31f, 0.61f)
            val shoulder = Offset(0.37f, 0.62f)
            val chest = Offset(0.45f, 0.62f)
            val hip = Offset(0.60f, 0.64f)
            val knee = Offset(0.74f, 0.65f)
            val ankle = Offset(0.76f, 0.82f)
            val wrist = Offset(0.39f, lerpF(0.53f, 0.30f, press))
            val elbow = Offset(lerpF(0.45f, 0.39f, press), lerpF(0.66f, 0.46f, press))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = Offset(shoulder.x + 0.02f, shoulder.y + 0.01f),
                lElbow = elbow, rElbow = Offset(elbow.x + 0.015f, elbow.y + 0.01f),
                lWrist = wrist, rWrist = Offset(wrist.x + 0.015f, wrist.y),
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = press,
                phaseLabel = if (press > 0.55f) "PRESS & SQUEEZE CHEST" else "CONTROLLED STRETCH",
                floorY = 0.84f
            )
        }

        ExerciseAnimType.OVERHEAD_PRESS -> {
            val press = wave
            val head = Offset(0.50f, 0.28f)
            val neck = Offset(0.50f, 0.35f)
            val chest = Offset(0.50f, 0.43f)
            val pelvis = Offset(0.50f, 0.57f)
            val lSh = Offset(0.40f, 0.38f)
            val rSh = Offset(0.60f, 0.38f)
            val lEl = Offset(lerpF(0.30f, 0.37f, press), lerpF(0.47f, 0.27f, press))
            val rEl = Offset(lerpF(0.70f, 0.63f, press), lerpF(0.47f, 0.27f, press))
            val lWr = Offset(lerpF(0.31f, 0.39f, press), lerpF(0.35f, 0.14f, press))
            val rWr = Offset(lerpF(0.69f, 0.61f, press), lerpF(0.35f, 0.14f, press))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = pelvis,
                lShoulder = lSh, rShoulder = rSh,
                lElbow = lEl, rElbow = rEl,
                lWrist = lWr, rWrist = rWr,
                lHip = Offset(0.44f, 0.58f), rHip = Offset(0.56f, 0.58f),
                lKnee = Offset(0.42f, 0.71f), rKnee = Offset(0.58f, 0.71f),
                lAnkle = Offset(0.41f, 0.83f), rAnkle = Offset(0.59f, 0.83f),
                isSideView = false,
                contractionIntensity = press,
                phaseLabel = if (press > 0.55f) "DRIVE OVERHEAD" else "LOWER TO SHOULDERS"
            )
        }

        ExerciseAnimType.LATERAL_RAISE -> {
            val lift = wave
            val head = Offset(0.50f, 0.24f)
            val neck = Offset(0.50f, 0.31f)
            val chest = Offset(0.50f, 0.40f)
            val pelvis = Offset(0.50f, 0.55f)
            val lSh = Offset(0.40f, 0.35f)
            val rSh = Offset(0.60f, 0.35f)
            val lEl = Offset(lerpF(0.36f, 0.26f, lift), lerpF(0.48f, 0.36f, lift))
            val rEl = Offset(lerpF(0.64f, 0.74f, lift), lerpF(0.48f, 0.36f, lift))
            val lWr = Offset(lerpF(0.37f, 0.14f, lift), lerpF(0.58f, 0.35f, lift))
            val rWr = Offset(lerpF(0.63f, 0.86f, lift), lerpF(0.58f, 0.35f, lift))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = pelvis,
                lShoulder = lSh, rShoulder = rSh,
                lElbow = lEl, rElbow = rEl,
                lWrist = lWr, rWrist = rWr,
                lHip = Offset(0.44f, 0.56f), rHip = Offset(0.56f, 0.56f),
                lKnee = Offset(0.43f, 0.70f), rKnee = Offset(0.57f, 0.70f),
                lAnkle = Offset(0.42f, 0.83f), rAnkle = Offset(0.58f, 0.83f),
                isSideView = false,
                contractionIntensity = lift,
                phaseLabel = if (lift > 0.55f) "SWEEP TO SHOULDER HEIGHT" else "CONTROLLED DESCENT"
            )
        }

        ExerciseAnimType.PULL_DOWN_UP -> {
            val pull = wave
            val head = Offset(0.50f, lerpF(0.31f, 0.25f, pull))
            val neck = Offset(0.50f, head.y + 0.07f)
            val chest = Offset(0.50f, neck.y + 0.09f)
            val pelvis = Offset(0.50f, chest.y + 0.15f)
            val lSh = Offset(0.40f, neck.y + 0.03f)
            val rSh = Offset(0.60f, neck.y + 0.03f)
            val lWr = Offset(lerpF(0.30f, 0.34f, pull), lerpF(0.16f, 0.33f, pull))
            val rWr = Offset(lerpF(0.70f, 0.66f, pull), lerpF(0.16f, 0.33f, pull))
            val lEl = Offset(lerpF(0.34f, 0.32f, pull), lerpF(0.28f, 0.45f, pull))
            val rEl = Offset(lerpF(0.66f, 0.68f, pull), lerpF(0.28f, 0.45f, pull))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = pelvis,
                lShoulder = lSh, rShoulder = rSh,
                lElbow = lEl, rElbow = rEl,
                lWrist = lWr, rWrist = rWr,
                lHip = Offset(0.44f, pelvis.y + 0.01f), rHip = Offset(0.56f, pelvis.y + 0.01f),
                lKnee = Offset(0.43f, pelvis.y + 0.13f), rKnee = Offset(0.57f, pelvis.y + 0.13f),
                lAnkle = Offset(0.42f, 0.83f), rAnkle = Offset(0.58f, 0.83f),
                isSideView = false,
                contractionIntensity = pull,
                phaseLabel = if (pull > 0.55f) "DRIVE ELBOWS DOWN · SQUEEZE LATS" else "FULL OVERHEAD STRETCH"
            )
        }

        ExerciseAnimType.BENT_ROW -> {
            val row = wave
            val ankle = Offset(0.44f, 0.83f)
            val knee = Offset(0.48f, 0.68f)
            val hip = Offset(0.39f, 0.54f)
            val shoulder = Offset(0.61f, 0.42f)
            val chest = lerpPt(hip, shoulder, 0.62f)
            val neck = Offset(0.67f, 0.38f)
            val head = Offset(0.73f, 0.34f)
            val elbow = Offset(lerpF(0.61f, 0.49f, row), lerpF(0.56f, 0.42f, row))
            val wrist = Offset(lerpF(0.62f, 0.55f, row), lerpF(0.69f, 0.53f, row))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = Offset(shoulder.x - 0.02f, shoulder.y + 0.01f),
                lElbow = elbow, rElbow = Offset(elbow.x - 0.02f, elbow.y + 0.01f),
                lWrist = wrist, rWrist = Offset(wrist.x - 0.02f, wrist.y),
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = row,
                phaseLabel = if (row > 0.55f) "ROW TO RIBS · SQUEEZE BACK" else "CONTROLLED REACH"
            )
        }

        ExerciseAnimType.BICEP_CURL -> {
            val curl = wave
            val ankle = Offset(0.46f, 0.83f)
            val knee = Offset(0.47f, 0.68f)
            val hip = Offset(0.46f, 0.53f)
            val chest = Offset(0.47f, 0.40f)
            val shoulder = Offset(0.47f, 0.33f)
            val neck = Offset(0.48f, 0.28f)
            val head = Offset(0.49f, 0.21f)
            val elbow = Offset(0.49f, 0.48f)
            val angle = lerpF(1.38f, -0.78f, curl)
            val wrist = Offset(
                elbow.x + cos(angle) * 0.145f,
                elbow.y + sin(angle) * 0.145f
            )
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = Offset(shoulder.x - 0.015f, shoulder.y),
                lElbow = elbow, rElbow = Offset(elbow.x - 0.015f, elbow.y),
                lWrist = wrist, rWrist = Offset(wrist.x - 0.01f, wrist.y),
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = curl,
                phaseLabel = if (curl > 0.55f) "CURL & PEAK BICEP SQUEEZE" else "SLOW 2-SEC LOWER"
            )
        }

        ExerciseAnimType.TRICEP_EXT_DIP -> {
            val ext = wave
            val ankle = Offset(0.44f, 0.83f)
            val knee = Offset(0.46f, 0.68f)
            val hip = Offset(0.44f, 0.54f)
            val shoulder = Offset(0.48f, 0.34f)
            val chest = lerpPt(hip, shoulder, 0.62f)
            val neck = Offset(0.50f, 0.29f)
            val head = Offset(0.52f, 0.22f)
            val elbow = Offset(0.51f, 0.47f)
            val angle = lerpF(-0.55f, 1.32f, ext)
            val wrist = Offset(
                elbow.x + cos(angle) * 0.145f,
                elbow.y + sin(angle) * 0.145f
            )
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = ext,
                phaseLabel = if (ext > 0.55f) "LOCK OUT TRICEPS HARD" else "BEND ELBOWS UNDER CONTROL"
            )
        }

        ExerciseAnimType.PRONE_FLOOR_PULL -> {
            val squeeze = wave
            val ankle = Offset(0.18f, lerpF(0.82f, 0.77f, squeeze))
            val knee = Offset(0.33f, 0.81f)
            val hip = Offset(0.48f, 0.80f)
            val chest = Offset(0.62f, lerpF(0.79f, 0.71f, squeeze))
            val shoulder = Offset(0.68f, lerpF(0.78f, 0.67f, squeeze))
            val neck = Offset(0.74f, lerpF(0.77f, 0.65f, squeeze))
            val head = Offset(0.80f, lerpF(0.76f, 0.62f, squeeze))
            val elbow = Offset(lerpF(0.77f, 0.60f, squeeze), lerpF(0.76f, 0.64f, squeeze))
            val wrist = Offset(lerpF(0.88f, 0.70f, squeeze), lerpF(0.77f, 0.67f, squeeze))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = squeeze,
                phaseLabel = if (squeeze > 0.55f) "LIFT CHEST & SQUEEZE LATS" else "REACH LONG & RESET"
            )
        }

        ExerciseAnimType.SQUAT -> {
            val depth = wave
            val ankle = Offset(0.50f, 0.83f)
            val knee = Offset(lerpF(0.51f, 0.61f, depth), lerpF(0.68f, 0.69f, depth))
            val hip = Offset(lerpF(0.48f, 0.38f, depth), lerpF(0.52f, 0.67f, depth))
            val shoulder = Offset(lerpF(0.49f, 0.50f, depth), lerpF(0.32f, 0.47f, depth))
            val chest = lerpPt(hip, shoulder, 0.62f)
            val neck = Offset(shoulder.x + 0.015f, shoulder.y - 0.05f)
            val head = Offset(neck.x + 0.015f, neck.y - 0.065f)
            val elbow = Offset(shoulder.x + lerpF(0.05f, 0.09f, depth), shoulder.y + 0.11f)
            val wrist = Offset(shoulder.x + lerpF(0.09f, 0.16f, depth), shoulder.y + 0.05f)
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = 0.35f + 0.65f * depth,
                phaseLabel = if (depth > 0.55f) "SIT BELOW PARALLEL · BRACE" else "DRIVE UP THROUGH MID-FOOT"
            )
        }

        ExerciseAnimType.HINGE_DEADLIFT -> {
            val hinge = wave
            val ankle = Offset(0.50f, 0.83f)
            val knee = Offset(lerpF(0.51f, 0.54f, hinge), 0.68f)
            val hip = Offset(lerpF(0.49f, 0.36f, hinge), lerpF(0.52f, 0.57f, hinge))
            val shoulder = Offset(lerpF(0.50f, 0.60f, hinge), lerpF(0.32f, 0.44f, hinge))
            val chest = lerpPt(hip, shoulder, 0.62f)
            val neck = Offset(lerpF(0.51f, 0.65f, hinge), lerpF(0.27f, 0.40f, hinge))
            val head = Offset(lerpF(0.52f, 0.70f, hinge), lerpF(0.20f, 0.36f, hinge))
            val elbow = Offset(lerpF(0.51f, 0.58f, hinge), lerpF(0.46f, 0.58f, hinge))
            val wrist = Offset(lerpF(0.53f, 0.57f, hinge), lerpF(0.59f, 0.72f, hinge))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = knee,
                lAnkle = ankle, rAnkle = ankle,
                isSideView = true,
                contractionIntensity = 1f - hinge * 0.6f,
                phaseLabel = if (hinge > 0.55f) "HINGE HIPS BACK · FLAT SPINE" else "SNAP HIPS FORWARD"
            )
        }

        ExerciseAnimType.LUNGE_STEP -> {
            val drop = wave
            val hip = Offset(0.50f, lerpF(0.53f, 0.63f, drop))
            val shoulder = Offset(0.51f, lerpF(0.33f, 0.43f, drop))
            val chest = lerpPt(hip, shoulder, 0.62f)
            val neck = Offset(0.52f, shoulder.y - 0.05f)
            val head = Offset(0.52f, neck.y - 0.065f)
            val fKnee = Offset(lerpF(0.61f, 0.65f, drop), lerpF(0.68f, 0.69f, drop))
            val fAnkle = Offset(0.65f, 0.83f)
            val bKnee = Offset(lerpF(0.40f, 0.37f, drop), lerpF(0.69f, 0.79f, drop))
            val bAnkle = Offset(0.28f, 0.83f)
            val elbow = Offset(0.49f, shoulder.y + 0.13f)
            val wrist = Offset(0.54f, shoulder.y + 0.24f)
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = fKnee, rKnee = bKnee,
                lAnkle = fAnkle, rAnkle = bAnkle,
                isSideView = true,
                contractionIntensity = 0.35f + 0.65f * drop,
                phaseLabel = if (drop > 0.55f) "DROP BACK KNEE WITH CONTROL" else "DRIVE THROUGH FRONT HEEL"
            )
        }

        ExerciseAnimType.FLOOR_CORE_SUPINE -> {
            val crunch = wave
            val hip = Offset(0.48f, 0.78f)
            val chest = Offset(lerpF(0.33f, 0.38f, crunch), lerpF(0.77f, 0.63f, crunch))
            val shoulder = Offset(lerpF(0.27f, 0.34f, crunch), lerpF(0.76f, 0.57f, crunch))
            val neck = Offset(shoulder.x - 0.04f, shoulder.y - 0.03f)
            val head = Offset(neck.x - 0.03f, neck.y - 0.05f)
            val knee = Offset(lerpF(0.66f, 0.58f, crunch), lerpF(0.77f, 0.62f, crunch))
            val ankle = Offset(lerpF(0.82f, 0.70f, crunch), lerpF(0.79f, 0.55f, crunch))
            val elbow = Offset(lerpF(0.32f, 0.44f, crunch), lerpF(0.71f, 0.58f, crunch))
            val wrist = Offset(lerpF(0.42f, 0.56f, crunch), lerpF(0.71f, 0.57f, crunch))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = knee, rKnee = Offset(knee.x + 0.04f, knee.y + 0.04f),
                lAnkle = ankle, rAnkle = Offset(ankle.x + 0.03f, ankle.y + 0.05f),
                isSideView = true,
                contractionIntensity = crunch,
                phaseLabel = if (crunch > 0.55f) "CRUNCH & BRACE ABS TIGHT" else "EXTEND WITH LOWER BACK FLAT"
            )
        }

        ExerciseAnimType.PLANK_CRAWL_CLIMBER -> {
            val drive = (altWave * 0.5f + 0.5f)
            val hip = Offset(0.49f, 0.64f)
            val shoulder = Offset(0.70f, 0.56f)
            val chest = lerpPt(hip, shoulder, 0.65f)
            val neck = Offset(0.75f, 0.53f)
            val head = Offset(0.81f, 0.51f)
            val wrist = Offset(0.71f, 0.82f)
            val elbow = Offset(0.705f, 0.69f)
            val lKnee = Offset(lerpF(0.34f, 0.56f, drive), lerpF(0.73f, 0.71f, drive))
            val lAnkle = Offset(lerpF(0.20f, 0.46f, drive), lerpF(0.81f, 0.78f, drive))
            val rKnee = Offset(lerpF(0.56f, 0.34f, drive), lerpF(0.71f, 0.73f, drive))
            val rAnkle = Offset(lerpF(0.46f, 0.20f, drive), lerpF(0.78f, 0.81f, drive))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = hip,
                lShoulder = shoulder, rShoulder = shoulder,
                lElbow = elbow, rElbow = elbow,
                lWrist = wrist, rWrist = wrist,
                lHip = hip, rHip = hip,
                lKnee = lKnee, rKnee = rKnee,
                lAnkle = lAnkle, rAnkle = rAnkle,
                isSideView = true,
                contractionIntensity = 0.65f + 0.35f * wave,
                phaseLabel = "KEEP HIPS LEVEL · CORE LOCKED"
            )
        }

        ExerciseAnimType.BURPEE_CARDIO -> {
            // Smooth 2-part athletic explosive jump <-> crouched drive
            val jump = wave
            val liftY = lerpF(0.10f, -0.07f, jump)
            val head = Offset(0.50f, 0.26f + liftY)
            val neck = Offset(0.50f, 0.33f + liftY)
            val chest = Offset(0.50f, 0.41f + liftY)
            val pelvis = Offset(0.50f, 0.55f + liftY)
            val lSh = Offset(0.41f, 0.36f + liftY)
            val rSh = Offset(0.59f, 0.36f + liftY)
            val lEl = Offset(lerpF(0.35f, 0.36f, jump), lerpF(0.48f, 0.24f, jump) + liftY * 0.5f)
            val rEl = Offset(lerpF(0.65f, 0.64f, jump), lerpF(0.48f, 0.24f, jump) + liftY * 0.5f)
            val lWr = Offset(lerpF(0.36f, 0.39f, jump), lerpF(0.58f, 0.13f, jump) + liftY * 0.3f)
            val rWr = Offset(lerpF(0.64f, 0.61f, jump), lerpF(0.58f, 0.13f, jump) + liftY * 0.3f)
            val lKn = Offset(lerpF(0.39f, 0.44f, jump), lerpF(0.69f, 0.67f, jump) + liftY * 0.5f)
            val rKn = Offset(lerpF(0.61f, 0.56f, jump), lerpF(0.69f, 0.67f, jump) + liftY * 0.5f)
            val lAn = Offset(lerpF(0.41f, 0.44f, jump), lerpF(0.83f, 0.77f, jump))
            val rAn = Offset(lerpF(0.59f, 0.56f, jump), lerpF(0.83f, 0.77f, jump))
            MannequinPose(
                head = head, neck = neck, chest = chest, pelvis = pelvis,
                lShoulder = lSh, rShoulder = rSh,
                lElbow = lEl, rElbow = rEl,
                lWrist = lWr, rWrist = rWr,
                lHip = Offset(0.44f, pelvis.y), rHip = Offset(0.56f, pelvis.y),
                lKnee = lKn, rKnee = rKn,
                lAnkle = lAn, rAnkle = rAn,
                isSideView = false,
                contractionIntensity = jump,
                phaseLabel = if (jump > 0.55f) "EXPLODE UPWARD" else "ABSORB & LOAD"
            )
        }
    }.let { pose ->
        if (pose.phaseLabel.isBlank()) pose.copy(phaseLabel = phaseText) else pose
    }
}
