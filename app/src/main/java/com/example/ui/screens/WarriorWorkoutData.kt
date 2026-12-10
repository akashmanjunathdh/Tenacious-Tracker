package com.example.ui.screens

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.components.FastBitmapVault

enum class WorkoutMode(
    val label: String,
    val subtitle: String
) {
    GYM(label = "GYM MODE", subtitle = "Gym Equipment"),
    HOME(label = "HOME MODE", subtitle = "Floor Only")
}

@Immutable
data class WorkoutExercise(
    val id: String,
    val name: String,
    val targetMuscle: String,
    val setsReps: String,
    val restLabel: String,
    val equipmentTag: String,
    val cue: String
)

@Immutable
data class FitnessArchetype(
    val id: String,
    val name: String,
    val shortTag: String,
    val formTitle: String,
    val muscleSummary: String,
    val physiqueFocus: String,
    val signatureLift: String,
    val motivationQuote: String,
    val estimatedMinutes: Int,
    val gymEquipmentSummary: String,
    val homeEquipmentSummary: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    @DrawableRes val imageRes: Int,
    val gymWorkouts: List<WorkoutExercise>,
    val homeWorkouts: List<WorkoutExercise>
)

/**
 * Curated 5-warrior specialist roster covering the complete fitness spectrum:
 * 1. Chest, Shoulders & Abs
 * 2. Back & Biceps
 * 3. Legs & Endurance
 * 4. Hybrid Athlete (Speed & Conditioning)
 * 5. Arms & Core Control
 */
val FITNESS_GYM_ROSTER: List<FitnessArchetype> = listOf(
    FitnessArchetype(
        id = "warrior_01",
        name = "Kane",
        shortTag = "CHEST",
        formTitle = "CHEST · SHOULDERS · ABS",
        muscleSummary = "Chest, Shoulders & Abs",
        physiqueFocus = "Sculpted Chest · Broad Delts · Chiseled Abs",
        signatureLift = "Barbell Bench Press & Overhead Press",
        motivationQuote = "Forge armor on the front line — every clean press builds unstoppable presence.",
        estimatedMinutes = 40,
        gymEquipmentSummary = "Barbell · Dumbbells · Cables · Bench",
        homeEquipmentSummary = "Floor Only · Zero Equipment",
        primaryColor = Color(0xFF0A84FF),
        secondaryColor = Color(0xFFFF1A1A),
        imageRes = R.drawable.img_warrior_push_1796882168426,
        gymWorkouts = listOf(
            WorkoutExercise(
                id = "w1_g1",
                name = "Flat Barbell Bench Press",
                targetMuscle = "Chest",
                setsReps = "4 × 6–8",
                restLabel = "2m rest",
                equipmentTag = "Barbell + Bench",
                cue = "Retract shoulder blades, lower to mid-chest under control, drive straight up."
            ),
            WorkoutExercise(
                id = "w1_g2",
                name = "Incline Dumbbell Press",
                targetMuscle = "Upper Chest",
                setsReps = "3 × 8–10",
                restLabel = "90s rest",
                equipmentTag = "Dumbbells + Bench",
                cue = "Set bench at 30°; stretch deep at the bottom without flaring elbows past 45°."
            ),
            WorkoutExercise(
                id = "w1_g3",
                name = "Seated Dumbbell Shoulder Press",
                targetMuscle = "Shoulders",
                setsReps = "4 × 8–10",
                restLabel = "90s rest",
                equipmentTag = "Dumbbells",
                cue = "Brace your core tight against the pad and press overhead without arching lower back."
            ),
            WorkoutExercise(
                id = "w1_g4",
                name = "Cable Lateral Raises",
                targetMuscle = "Side Delts",
                setsReps = "3 × 12–15",
                restLabel = "60s rest",
                equipmentTag = "Cable Machine",
                cue = "Sweep out wide to shoulder height with a slight elbow bend; pause at the top."
            ),
            WorkoutExercise(
                id = "w1_g5",
                name = "Rope Tricep Pushdowns",
                targetMuscle = "Triceps",
                setsReps = "3 × 10–12",
                restLabel = "60s rest",
                equipmentTag = "Cable Rope",
                cue = "Pin elbows to your ribs and split the rope apart at full lockout."
            ),
            WorkoutExercise(
                id = "w1_g6",
                name = "Hanging Leg Raises",
                targetMuscle = "Lower Abs",
                setsReps = "3 × 12–15",
                restLabel = "60s rest",
                equipmentTag = "Pull-Up Bar",
                cue = "Curl your pelvis up smoothly rather than swinging your legs with momentum."
            ),
            WorkoutExercise(
                id = "w1_g7",
                name = "Cable Chest Flyes",
                targetMuscle = "Inner Chest",
                setsReps = "3 × 12–15",
                restLabel = "60s rest",
                equipmentTag = "Cable Crossover",
                cue = "Keep a slight bend in elbows and bring hands together in a wide hugging arc."
            ),
            WorkoutExercise(
                id = "w1_g8",
                name = "Weighted Decline Sit-Ups",
                targetMuscle = "Upper Abs",
                setsReps = "3 × 15",
                restLabel = "45s rest",
                equipmentTag = "Decline Bench",
                cue = "Hold a light plate at your chest and lower slowly vertebra by vertebra."
            )
        ),
        homeWorkouts = listOf(
            WorkoutExercise(
                id = "w1_h1",
                name = "Standard Push-Ups",
                targetMuscle = "Chest",
                setsReps = "4 × 12–20",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Keep body rigid in a straight line; touch chest close to the floor on every rep."
            ),
            WorkoutExercise(
                id = "w1_h2",
                name = "Pike Push-Ups",
                targetMuscle = "Shoulders",
                setsReps = "4 × 8–12",
                restLabel = "75s rest",
                equipmentTag = "Floor",
                cue = "Hike hips high into an inverted V and lower your forehead in front of your hands."
            ),
            WorkoutExercise(
                id = "w1_h3",
                name = "Wide-Grip Push-Ups",
                targetMuscle = "Outer Chest",
                setsReps = "3 × 12–15",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Place hands wider than shoulders and squeeze your pecs hard at the top."
            ),
            WorkoutExercise(
                id = "w1_h4",
                name = "Pseudo-Planche Lean Holds",
                targetMuscle = "Front Delts",
                setsReps = "3 × 30s",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Turn fingers slightly outward in a plank and lean shoulders forward over wrists."
            ),
            WorkoutExercise(
                id = "w1_h5",
                name = "Hollow Body Hold",
                targetMuscle = "Deep Abs",
                setsReps = "3 × 35–45s",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Press your lower back flat into the floor with arms overhead and legs extended."
            ),
            WorkoutExercise(
                id = "w1_h6",
                name = "Slow Bicycle Crunches",
                targetMuscle = "Abs & Obliques",
                setsReps = "3 × 20 total",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Rotate your shoulder toward the opposite knee with a 1-second pause each side."
            ),
            WorkoutExercise(
                id = "w1_h7",
                name = "Flutter Kicks",
                targetMuscle = "Lower Abs",
                setsReps = "3 × 30s",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Keep legs straight a few inches off the floor and brace lower back flat."
            ),
            WorkoutExercise(
                id = "w1_h8",
                name = "Forearm Plank Finisher",
                targetMuscle = "Full Core",
                setsReps = "3 × 60s",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Squeeze glutes and brace abs like taking a punch; breathe steadily."
            )
        )
    ),
    FitnessArchetype(
        id = "warrior_02",
        name = "Magnus",
        shortTag = "BACK",
        formTitle = "BACK · BICEPS · GRIP",
        muscleSummary = "Back, Biceps & Grip",
        physiqueFocus = "Winged Lats · Thick Traps · Peaked Biceps",
        signatureLift = "Weighted Pull-Ups & Barbell Rows",
        motivationQuote = "Pull heavy, stand tall — a thick back carries every challenge in life.",
        estimatedMinutes = 40,
        gymEquipmentSummary = "Pull-Up Bar · Barbell · Cables · Dumbbells",
        homeEquipmentSummary = "Floor Only · Zero Equipment",
        primaryColor = Color(0xFF00D4FF),
        secondaryColor = Color(0xFF0A84FF),
        imageRes = R.drawable.img_warrior_pull_1796882159447,
        gymWorkouts = listOf(
            WorkoutExercise(
                id = "w2_g1",
                name = "Lat Pulldown / Pull-Ups",
                targetMuscle = "Lats",
                setsReps = "4 × 8–10",
                restLabel = "90s rest",
                equipmentTag = "Cable / Bar",
                cue = "Drive elbows down toward your pockets and pause with the bar at upper chest."
            ),
            WorkoutExercise(
                id = "w2_g2",
                name = "Barbell Bent-Over Row",
                targetMuscle = "Mid Back",
                setsReps = "4 × 6–8",
                restLabel = "2m rest",
                equipmentTag = "Barbell",
                cue = "Hinge at 45° with a flat spine and row the bar firmly toward your lower ribs."
            ),
            WorkoutExercise(
                id = "w2_g3",
                name = "Seated Cable Row",
                targetMuscle = "Back Thickness",
                setsReps = "3 × 10–12",
                restLabel = "75s rest",
                equipmentTag = "Cable Row",
                cue = "Keep torso steady and squeeze shoulder blades together for a full second."
            ),
            WorkoutExercise(
                id = "w2_g4",
                name = "Rope Face Pulls",
                targetMuscle = "Rear Delts",
                setsReps = "3 × 15",
                restLabel = "60s rest",
                equipmentTag = "Cable Rope",
                cue = "Pull rope toward your forehead while externally rotating thumbs backward."
            ),
            WorkoutExercise(
                id = "w2_g5",
                name = "EZ-Bar Bicep Curls",
                targetMuscle = "Biceps",
                setsReps = "3 × 10–12",
                restLabel = "60s rest",
                equipmentTag = "EZ-Bar",
                cue = "Keep elbows locked at your sides and lower slowly over 2 full seconds."
            ),
            WorkoutExercise(
                id = "w2_g6",
                name = "Dumbbell Hammer Curls",
                targetMuscle = "Biceps & Forearms",
                setsReps = "3 × 12",
                restLabel = "60s rest",
                equipmentTag = "Dumbbells",
                cue = "Neutral palms-facing grip; curl smoothly without swinging your torso."
            ),
            WorkoutExercise(
                id = "w2_g7",
                name = "Straight-Arm Cable Pulldown",
                targetMuscle = "Lower Lats",
                setsReps = "3 × 12–15",
                restLabel = "60s rest",
                equipmentTag = "Cable Bar",
                cue = "Keep arms nearly straight and sweep the bar down to your thighs using pure lats."
            ),
            WorkoutExercise(
                id = "w2_g8",
                name = "Dumbbell Shrugs & Dead Hang",
                targetMuscle = "Traps & Grip",
                setsReps = "3 × 15 + 30s",
                restLabel = "60s rest",
                equipmentTag = "Dumbbells / Bar",
                cue = "Elevate traps straight up toward ears without rolling shoulders, then hang tight."
            )
        ),
        homeWorkouts = listOf(
            WorkoutExercise(
                id = "w2_h1",
                name = "Prone Superman Lat Pulls",
                targetMuscle = "Lats & Mid Back",
                setsReps = "4 × 15",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Lie face down, lift chest slightly, and pull elbows tightly back toward your ribs."
            ),
            WorkoutExercise(
                id = "w2_h2",
                name = "Reverse Snow Angels",
                targetMuscle = "Upper Back & Traps",
                setsReps = "4 × 12 slow",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Face down, sweep straight arms from hips to overhead while keeping hands off the floor."
            ),
            WorkoutExercise(
                id = "w2_h3",
                name = "Prone Y-T-W Raises",
                targetMuscle = "Rear Delts & Scapula",
                setsReps = "3 × 10 rounds",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Hold each Y, T, and W letter for 2 seconds with thumbs pointing up."
            ),
            WorkoutExercise(
                id = "w2_h4",
                name = "Floor Sliding Body Pulls",
                targetMuscle = "Lats & Biceps",
                setsReps = "3 × 12",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Lie flat on a smooth floor, plant palms ahead, and drag torso forward using your lats."
            ),
            WorkoutExercise(
                id = "w2_h5",
                name = "Isometric Leg-Resistance Curls",
                targetMuscle = "Biceps",
                setsReps = "3 × 12 / arm",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Hook hand under bent knee while seated and curl upward against steady leg resistance."
            ),
            WorkoutExercise(
                id = "w2_h6",
                name = "Slow Bird-Dog Holds",
                targetMuscle = "Lower Back & Core",
                setsReps = "3 × 10 / side",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Extend opposite arm and leg straight out and hold 2 seconds without twisting hips."
            ),
            WorkoutExercise(
                id = "w2_h7",
                name = "Floor Swimmer Pulls",
                targetMuscle = "Upper Back Endurance",
                setsReps = "3 × 30s",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Alternate lifting opposite arm and leg face down with controlled upper-back tension."
            ),
            WorkoutExercise(
                id = "w2_h8",
                name = "Supine Floor Elbow Drives",
                targetMuscle = "Mid Back Squeeze",
                setsReps = "3 × 15",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Lie on your back, dig elbows into the floor, and lift upper back off the ground."
            )
        )
    ),
    FitnessArchetype(
        id = "warrior_03",
        name = "Titus",
        shortTag = "LEGS",
        formTitle = "LEGS · POWER · ENDURANCE",
        muscleSummary = "Legs & Lower Endurance",
        physiqueFocus = "Granite Quads · Explosive Glutes · Endless Stamina",
        signatureLift = "Barbell Back Squat & Romanian Deadlift",
        motivationQuote = "Strength starts from the ground up — never skip the foundation.",
        estimatedMinutes = 45,
        gymEquipmentSummary = "Squat Rack · Barbell · Dumbbells · Leg Machine",
        homeEquipmentSummary = "Floor Only · Zero Equipment",
        primaryColor = Color(0xFFFF1A1A),
        secondaryColor = Color(0xFF0A84FF),
        imageRes = R.drawable.img_warrior_legs_1796882158991,
        gymWorkouts = listOf(
            WorkoutExercise(
                id = "w3_g1",
                name = "Barbell Back Squat",
                targetMuscle = "Quads & Glutes",
                setsReps = "4 × 6–8",
                restLabel = "2m 30s rest",
                equipmentTag = "Squat Rack",
                cue = "Brace core, sit hips down below parallel, and drive smoothly through mid-foot."
            ),
            WorkoutExercise(
                id = "w3_g2",
                name = "Romanian Deadlift (RDL)",
                targetMuscle = "Hamstrings & Glutes",
                setsReps = "4 × 8–10",
                restLabel = "2m rest",
                equipmentTag = "Barbell / DBs",
                cue = "Push hips straight back with soft knees until you feel a deep hamstring stretch."
            ),
            WorkoutExercise(
                id = "w3_g3",
                name = "Dumbbell Bulgarian Split Squat",
                targetMuscle = "Unilateral Quads",
                setsReps = "3 × 10 / leg",
                restLabel = "90s rest",
                equipmentTag = "Dumbbells + Bench",
                cue = "Keep torso slightly leaned forward and drive through your front heel."
            ),
            WorkoutExercise(
                id = "w3_g4",
                name = "Leg Press Machine",
                targetMuscle = "Quad Volume",
                setsReps = "3 × 12",
                restLabel = "90s rest",
                equipmentTag = "Leg Press",
                cue = "Lower sled deep without lifting your lower back off the pad; do not lock knees."
            ),
            WorkoutExercise(
                id = "w3_g5",
                name = "Seated Leg Curl Machine",
                targetMuscle = "Hamstrings",
                setsReps = "3 × 12",
                restLabel = "60s rest",
                equipmentTag = "Leg Curl",
                cue = "Lock thigh pad snug and pull heels all the way under with a 1-second squeeze."
            ),
            WorkoutExercise(
                id = "w3_g6",
                name = "Dumbbell Walking Lunges",
                targetMuscle = "Glutes & Stamina",
                setsReps = "3 × 20 steps",
                restLabel = "75s rest",
                equipmentTag = "Dumbbells",
                cue = "Take long athletic strides with upright posture and controlled knee descent."
            ),
            WorkoutExercise(
                id = "w3_g7",
                name = "Standing Calf Raises",
                targetMuscle = "Calves",
                setsReps = "4 × 15",
                restLabel = "45s rest",
                equipmentTag = "Calf Machine",
                cue = "Pause 2 seconds in the bottom stretch and rise all the way onto your big toes."
            ),
            WorkoutExercise(
                id = "w3_g8",
                name = "Incline Treadmill / Sled Push",
                targetMuscle = "Leg Endurance",
                setsReps = "5 × 30s",
                restLabel = "60s rest",
                equipmentTag = "Sled / Treadmill",
                cue = "Short, powerful driving steps to flood the legs with conditioning stamina."
            )
        ),
        homeWorkouts = listOf(
            WorkoutExercise(
                id = "w3_h1",
                name = "Tempo Bodyweight Squats",
                targetMuscle = "Quads",
                setsReps = "4 × 20",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Take 3 full seconds on the way down, pause 1 second at the bottom, stand tall."
            ),
            WorkoutExercise(
                id = "w3_h2",
                name = "Alternating Reverse Lunges",
                targetMuscle = "Glutes & Quads",
                setsReps = "4 × 12 / leg",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Step back softly, lightly kiss the floor with your rear knee, and drive up."
            ),
            WorkoutExercise(
                id = "w3_h3",
                name = "Single-Leg Glute Bridges",
                targetMuscle = "Hamstrings & Glutes",
                setsReps = "3 × 15 / leg",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Drive through the planted heel and squeeze your glute hard at full hip extension."
            ),
            WorkoutExercise(
                id = "w3_h4",
                name = "Explosive Jump Squats",
                targetMuscle = "Lower Power",
                setsReps = "3 × 12",
                restLabel = "75s rest",
                equipmentTag = "Floor",
                cue = "Explode straight upward and land silently on the balls of your feet into the next rep."
            ),
            WorkoutExercise(
                id = "w3_h5",
                name = "Sumo Squat Pulses",
                targetMuscle = "Inner Thighs & Glutes",
                setsReps = "3 × 20 pulses",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Wide stance with toes turned out; stay low and pulse steadily without standing up."
            ),
            WorkoutExercise(
                id = "w3_h6",
                name = "Hamstring Walkouts (Floor)",
                targetMuscle = "Hamstrings",
                setsReps = "3 × 10 walkouts",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "From a glute bridge, walk heels forward in small steps until legs nearly straighten."
            ),
            WorkoutExercise(
                id = "w3_h7",
                name = "Wall Sit / Isometric Squat Hold",
                targetMuscle = "Quad Endurance",
                setsReps = "3 × 45–60s",
                restLabel = "60s rest",
                equipmentTag = "Floor / Wall",
                cue = "Hold thighs parallel to the ground with knees stacked cleanly over ankles."
            ),
            WorkoutExercise(
                id = "w3_h8",
                name = "Single-Leg Floor Calf Raises",
                targetMuscle = "Calves",
                setsReps = "4 × 18 / leg",
                restLabel = "30s rest",
                equipmentTag = "Floor",
                cue = "Rise high onto the ball of one foot with controlled 1-second pauses at the top."
            )
        )
    ),
    FitnessArchetype(
        id = "warrior_04",
        name = "Jax",
        shortTag = "ATHLETE",
        formTitle = "HYBRID ATHLETE · ENGINE",
        muscleSummary = "Speed, Agility & Conditioning",
        physiqueFocus = "Lean Explosive Muscle · Sprint Power · Iron Lungs",
        signatureLift = "Kettlebell Swings & Sprint Intervals",
        motivationQuote = "Move like lightning, recover like steel — outlast everyone in the room.",
        estimatedMinutes = 35,
        gymEquipmentSummary = "Kettlebells · Plyo Box · Rower/Bike · Ropes",
        homeEquipmentSummary = "Floor Only · Zero Equipment",
        primaryColor = Color(0xFF0A84FF),
        secondaryColor = Color(0xFF00D4FF),
        imageRes = R.drawable.img_warrior_athlete_1796882161449,
        gymWorkouts = listOf(
            WorkoutExercise(
                id = "w4_g1",
                name = "Kettlebell Swings",
                targetMuscle = "Explosive Hips",
                setsReps = "4 × 15–20",
                restLabel = "60s rest",
                equipmentTag = "Kettlebell",
                cue = "Snap hips explosively forward to float the bell to chest height; arms stay relaxed."
            ),
            WorkoutExercise(
                id = "w4_g2",
                name = "Plyometric Box Jumps",
                targetMuscle = "Fast-Twitch Legs",
                setsReps = "4 × 8",
                restLabel = "75s rest",
                equipmentTag = "Plyo Box",
                cue = "Swing arms, leap softly onto the box, stand fully tall, and step back down."
            ),
            WorkoutExercise(
                id = "w4_g3",
                name = "Rowing / Assault Bike Sprints",
                targetMuscle = "Cardio Engine",
                setsReps = "6 × 20s max",
                restLabel = "40s easy",
                equipmentTag = "Bike / Rower",
                cue = "Empty the tank for 20 seconds, then spin lightly for 40 seconds to recover."
            ),
            WorkoutExercise(
                id = "w4_g4",
                name = "Battle Rope Slams",
                targetMuscle = "Upper Conditioning",
                setsReps = "4 × 30s",
                restLabel = "45s rest",
                equipmentTag = "Battle Ropes",
                cue = "Drop into an athletic quarter-squat and send fast waves all the way to the anchor."
            ),
            WorkoutExercise(
                id = "w4_g5",
                name = "Medicine Ball Overhead Slams",
                targetMuscle = "Explosive Core",
                setsReps = "4 × 12",
                restLabel = "45s rest",
                equipmentTag = "Slam Ball",
                cue = "Reach tall onto toes, slam the ball violently into the floor, catch and repeat."
            ),
            WorkoutExercise(
                id = "w4_g6",
                name = "Heavy Farmer's Carries",
                targetMuscle = "Core & Grip",
                setsReps = "4 × 40m",
                restLabel = "60s rest",
                equipmentTag = "Dumbbells / KBs",
                cue = "Walk briskly with chest proud, shoulders packed down, and zero side-to-side sway."
            ),
            WorkoutExercise(
                id = "w4_g7",
                name = "Dumbbell Thrusters",
                targetMuscle = "Total-Body Power",
                setsReps = "3 × 12",
                restLabel = "75s rest",
                equipmentTag = "Dumbbells",
                cue = "Squat deep with weights at shoulders and use leg drive to press straight overhead."
            ),
            WorkoutExercise(
                id = "w4_g8",
                name = "Cable Rotational Woodchoppers",
                targetMuscle = "Athletic Core",
                setsReps = "3 × 12 / side",
                restLabel = "45s rest",
                equipmentTag = "Cable Machine",
                cue = "Pivot your back foot and whip power cleanly from hips through your obliques."
            )
        ),
        homeWorkouts = listOf(
            WorkoutExercise(
                id = "w4_h1",
                name = "Chest-to-Floor Burpees",
                targetMuscle = "Full-Body Engine",
                setsReps = "4 × 12–15",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Drop smoothly to the floor, snap feet forward, and jump vertically with hands overhead."
            ),
            WorkoutExercise(
                id = "w4_h2",
                name = "Sprint Mountain Climbers",
                targetMuscle = "Cardio & Core",
                setsReps = "4 × 40s",
                restLabel = "30s rest",
                equipmentTag = "Floor",
                cue = "Keep hips low in a tight plank and drive knees rapidly toward your chest."
            ),
            WorkoutExercise(
                id = "w4_h3",
                name = "Lateral Skater Hops",
                targetMuscle = "Agility & Glutes",
                setsReps = "4 × 16 total",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Bound explosively side to side and stick each single-leg landing for a split second."
            ),
            WorkoutExercise(
                id = "w4_h4",
                name = "High Knees Sprint in Place",
                targetMuscle = "Speed & Stamina",
                setsReps = "4 × 30s",
                restLabel = "30s rest",
                equipmentTag = "Floor",
                cue = "Pump arms fast and snap knees above hip height on the balls of your feet."
            ),
            WorkoutExercise(
                id = "w4_h5",
                name = "Split Squat Jumps",
                targetMuscle = "Explosive Legs",
                setsReps = "3 × 12 total",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Switch legs mid-air from a lunge stance and absorb the landing smoothly."
            ),
            WorkoutExercise(
                id = "w4_h6",
                name = "Floor Bear Crawl",
                targetMuscle = "Full-Body Control",
                setsReps = "3 × 30s",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Hover knees 2 inches off the floor and move opposite hand and foot cleanly."
            ),
            WorkoutExercise(
                id = "w4_h7",
                name = "Plank Shoulder Taps",
                targetMuscle = "Anti-Rotation Core",
                setsReps = "3 × 20 taps",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Widen feet slightly and tap opposite shoulder without letting your hips rock."
            ),
            WorkoutExercise(
                id = "w4_h8",
                name = "Fast Jumping Jacks Finisher",
                targetMuscle = "Aerobic Flush",
                setsReps = "3 × 45s",
                restLabel = "30s rest",
                equipmentTag = "Floor",
                cue = "Crisp full-range arm sweeps overhead on light, springy ankles."
            )
        )
    ),
    FitnessArchetype(
        id = "warrior_05",
        name = "Dante",
        shortTag = "ARMS · CORE",
        formTitle = "ARMS · CORE · CONTROL",
        muscleSummary = "Arms, Trunk & Calisthenics",
        physiqueFocus = "Horseshoe Triceps · Sculpted Biceps · Iron Core",
        signatureLift = "Weighted Dips & Ab-Wheel Rollouts",
        motivationQuote = "Master your own bodyweight and you master every bar you ever touch.",
        estimatedMinutes = 35,
        gymEquipmentSummary = "Dip Bars · Dumbbells · Cables · Ab Wheel",
        homeEquipmentSummary = "Floor Only · Zero Equipment",
        primaryColor = Color(0xFFFF1A1A),
        secondaryColor = Color(0xFF0A84FF),
        imageRes = R.drawable.img_warrior_core_1796882161746,
        gymWorkouts = listOf(
            WorkoutExercise(
                id = "w5_g1",
                name = "Parallel-Bar Dips",
                targetMuscle = "Triceps & Chest",
                setsReps = "4 × 8–10",
                restLabel = "90s rest",
                equipmentTag = "Dip Station",
                cue = "Stay upright to target triceps; lower until upper arms reach parallel and lock out."
            ),
            WorkoutExercise(
                id = "w5_g2",
                name = "Incline Dumbbell Curls",
                targetMuscle = "Biceps Long Head",
                setsReps = "3 × 10–12",
                restLabel = "60s rest",
                equipmentTag = "Dumbbells + Bench",
                cue = "Let arms hang slightly behind your torso for a deep stretch before curling up."
            ),
            WorkoutExercise(
                id = "w5_g3",
                name = "Overhead Cable Tricep Extension",
                targetMuscle = "Triceps Long Head",
                setsReps = "3 × 12",
                restLabel = "60s rest",
                equipmentTag = "Cable Rope",
                cue = "Keep elbows pointed forward and extend completely overhead with tight control."
            ),
            WorkoutExercise(
                id = "w5_g4",
                name = "Preacher / Concentration Curls",
                targetMuscle = "Bicep Peak",
                setsReps = "3 × 10–12",
                restLabel = "60s rest",
                equipmentTag = "Bench + DB",
                cue = "Eliminate shoulder swing and squeeze hard at the top of every single curl."
            ),
            WorkoutExercise(
                id = "w5_g5",
                name = "EZ-Bar Skull Crushers",
                targetMuscle = "Triceps Mass",
                setsReps = "3 × 10",
                restLabel = "75s rest",
                equipmentTag = "EZ-Bar + Bench",
                cue = "Lower bar slowly behind your forehead while keeping upper arms angled back."
            ),
            WorkoutExercise(
                id = "w5_g6",
                name = "Reverse-Grip Cable Curls",
                targetMuscle = "Forearms & Brachialis",
                setsReps = "3 × 12–15",
                restLabel = "45s rest",
                equipmentTag = "Cable Bar",
                cue = "Overhand grip with straight wrists to build thick, vascular forearms."
            ),
            WorkoutExercise(
                id = "w5_g7",
                name = "Kneeling Cable Crunches",
                targetMuscle = "Weighted Abs",
                setsReps = "4 × 15",
                restLabel = "60s rest",
                equipmentTag = "Cable Rope",
                cue = "Round your spine downward toward your knees instead of hinging at the hips."
            ),
            WorkoutExercise(
                id = "w5_g8",
                name = "Ab-Wheel Rollouts",
                targetMuscle = "Deep Core",
                setsReps = "3 × 10–12",
                restLabel = "60s rest",
                equipmentTag = "Ab Wheel",
                cue = "Tuck tailbone under, roll out slowly without sagging your lower back, pull back tight."
            )
        ),
        homeWorkouts = listOf(
            WorkoutExercise(
                id = "w5_h1",
                name = "Diamond Push-Ups",
                targetMuscle = "Triceps",
                setsReps = "4 × 10–15",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Form a triangle with thumbs and index fingers under chest; keep elbows tucked in."
            ),
            WorkoutExercise(
                id = "w5_h2",
                name = "Bodyweight Sphinx Push-Ups",
                targetMuscle = "Triceps Isolation",
                setsReps = "3 × 10–12",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Start in forearm plank and press palms firmly into the floor to lift elbows straight."
            ),
            WorkoutExercise(
                id = "w5_h3",
                name = "Close-Grip Reverse-Hand Push-Ups",
                targetMuscle = "Biceps & Forearms",
                setsReps = "3 × 8–12",
                restLabel = "60s rest",
                equipmentTag = "Floor",
                cue = "Turn fingers back toward your feet slightly and lean forward for intense arm tension."
            ),
            WorkoutExercise(
                id = "w5_h4",
                name = "Commandos (Plank Up-Downs)",
                targetMuscle = "Arms & Core",
                setsReps = "3 × 12 total",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Climb smoothly from forearms to hands while keeping hips locked square to the floor."
            ),
            WorkoutExercise(
                id = "w5_h5",
                name = "V-Ups / Tuck-Ups",
                targetMuscle = "Full Abs",
                setsReps = "4 × 14",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Snap torso and legs up together to meet at the top, then lower slowly under control."
            ),
            WorkoutExercise(
                id = "w5_h6",
                name = "Side Plank Hip Dips",
                targetMuscle = "Obliques",
                setsReps = "3 × 12 / side",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Stack feet, dip bottom hip just above the floor, and drive high with your side core."
            ),
            WorkoutExercise(
                id = "w5_h7",
                name = "Seated Russian Twists",
                targetMuscle = "Obliques & Trunk",
                setsReps = "3 × 20 total",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Lean back slightly with tight abs and touch the floor cleanly on each side."
            ),
            WorkoutExercise(
                id = "w5_h8",
                name = "Slow Dead Bug",
                targetMuscle = "Core Stability",
                setsReps = "3 × 12 / side",
                restLabel = "45s rest",
                equipmentTag = "Floor",
                cue = "Glue lower back to the floor while extending opposite arm and leg slowly."
            )
        )
    )
)

/**
 * Quietly decodes downsampled Gym thumbnails & initial posters on Dispatchers.IO so opening
 * the Gym tab and swiping through all 5 warriors is instant at locked 120fps.
 */
suspend fun prewarmGymAssets(context: Context) {
    val thumbIds = FITNESS_GYM_ROSTER.map { it.imageRes }
    FastBitmapVault.prewarm(context, thumbIds, maxPx = 160, opaque = true)
    FastBitmapVault.prewarm(context, thumbIds, maxPx = 760, opaque = true)
}
