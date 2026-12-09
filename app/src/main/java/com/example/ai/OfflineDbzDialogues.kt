package com.example.ai

import androidx.compose.runtime.Immutable

enum class DialogueTier {
    IGNITE,
    MOMENTUM,
    CORE
}

@Immutable
data class OfflineDbzDialogue(
    val id: String,
    val text: String,
    val tier: DialogueTier
)

/**
 * 100% offline pre-saved dialogue vault for all 6 DBZ warriors (96 total lines: 16 per character).
 * Written with natural contractions and rhythmic punctuation for crisp, cinema-like spoken delivery
 * through the on-device offline TTS + studio deep-bass vocal mastering pipeline.
 */
object OfflineDbzDialogues {

    private val dialoguesByCharacter: Map<DbzCharacter, List<OfflineDbzDialogue>> = mapOf(
        DbzCharacter.GOKU to listOf(
            OfflineDbzDialogue(
                id = "goku_01",
                text = "Come on, don't quit before the real fight even starts! Every tough rep is just your next power-up waiting to happen.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "goku_02",
                text = "Hey, I've been knocked flat plenty of times, and I always get back up stronger. Lace up and give today everything you've got!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "goku_03",
                text = "Limits are just walls waiting to be smashed. Start with one solid win today, and watch your power level climb!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "goku_04",
                text = "Getting stronger is the best part of the journey! Stop staring at the mountain and take that first step right now.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "goku_05",
                text = "Even a rough day counts when you refuse to back down. Show up, put in the work, and surprise yourself!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "goku_06",
                text = "Whoa, look at that streak! You're really heating up now, so let's push past your limit and go even further beyond!",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "goku_07",
                text = "That's the Saiyan spirit I love to see! Don't slow down now — the best breakthroughs happen when you think you're done.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "goku_08",
                text = "Your power level is climbing fast! Keep that focus sharp and turn today's training into tomorrow's warm-up.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "goku_09",
                text = "Haha, now you're moving like a true fighter! Stay hungry, stay humble, and crush the next goal in front of you.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "goku_10",
                text = "You've already proven you can handle the heat. Now let's see what happens when you turn up the gravity!",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "goku_11",
                text = "Power comes in response to a need, not a desire. Create the need, show up daily, and earn your transformation!",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "goku_12",
                text = "I don't train to be better than anyone else — I train to beat the version of me from yesterday.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "goku_13",
                text = "You never know how strong you can really become until you refuse to stop training. Let's make today count!",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "goku_14",
                text = "Hard days forge the strongest fighters. Smile at the challenge, lock in, and finish what you started!",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "goku_15",
                text = "A real warrior doesn't wait to feel ready. Step into the ring, trust your habits, and unleash your best!",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "goku_16",
                text = "No shortcuts, no excuses — just pure heart and relentless training. You've got way more left in the tank!",
                tier = DialogueTier.CORE
            )
        ),

        DbzCharacter.VEGETA to listOf(
            OfflineDbzDialogue(
                id = "vegeta_01",
                text = "Pathetic! Are you really going to let a lazy morning defeat you? Stand up, crush your checklist, and act like an elite!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "vegeta_02",
                text = "Excuses are the armor of the weak. Stop whining about how tired you feel and conquer the work in front of you!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "vegeta_03",
                text = "A true Saiyan warrior never begs for an easier day. Drag yourself off the floor and earn your pride right now!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "vegeta_04",
                text = "Comfort is poison, and you've been drinking it all week. Snap out of it, lock in, and execute every single habit!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "vegeta_05",
                text = "Do you think greatness waits for you to feel motivated? Move! Discipline is what separates royalty from the crowd!",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "vegeta_06",
                text = "Hmph. Not bad — you're finally showing signs of real grit. Don't get smug; push harder and dominate the rest of this week!",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "vegeta_07",
                text = "At last, some worthy results! Now double your focus, because the moment you relax is the moment you fall behind.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "vegeta_08",
                text = "Your consistency is sharpening into a real weapon. Keep grinding until your worst day still beats everyone else's best!",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "vegeta_09",
                text = "Impressive momentum — for a warm-up. Shatter your own standard today and prove that yesterday wasn't luck!",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "vegeta_10",
                text = "You've tasted discipline, so never go back to mediocrity. Stay ruthless and claim every single day on that board!",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "vegeta_11",
                text = "Push through the pain! Giving up hurts a thousand times worse than the sweat you're afraid of right now.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "vegeta_12",
                text = "Strength is the only thing that matters in this world. Everything else is just a delusion for the weak — now get to work!",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "vegeta_13",
                text = "You have the blood of a warrior, not a spectator. Stop negotiating with your excuses and finish the mission!",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "vegeta_14",
                text = "Pride isn't loud talk — pride is showing up when nobody is watching and refusing to break your own word.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "vegeta_15",
                text = "Every missed habit is a surrender. Stand tall, tighten your grip, and prove you deserve to stand at the summit!",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "vegeta_16",
                text = "I didn't surpass my limits by waiting for permission. Command your mind, crush the day, and leave zero doubt!",
                tier = DialogueTier.CORE
            )
        ),

        DbzCharacter.BEERUS to listOf(
            OfflineDbzDialogue(
                id = "beerus_01",
                text = "Honestly, watching mortals negotiate with their alarm clock is exhausting. Finish your habits today, before I erase your excuses myself.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "beerus_02",
                text = "How terribly unimpressive. A warrior who skips their own training isn't even worth waking up from a nap to destroy.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "beerus_03",
                text = "Before creation comes destruction — so destroy that laziness immediately, or don't bother pretending you want greatness.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "beerus_04",
                text = "You call that effort? My patience is thin and my standards are divine. Get up and show me something worthy of a god.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "beerus_05",
                text = "Mediocrity is such a dull flavor. Spare me the excuses and execute one flawless day, starting this very second.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "beerus_06",
                text = "Well now, look who finally decided to be interesting. Keep that streak alive — I do enjoy watching a mortal exceed expectations.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "beerus_07",
                text = "Hm, not half bad. Your discipline has a crisp edge today; maintain it, and perhaps I'll spare your comfort zone.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "beerus_08",
                text = "A rare sight — a mortal who actually honors their word. Don't ruin this delightful momentum by getting careless now.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "beerus_09",
                text = "Your consistency is almost respectable. Push a little further and show me how high this little spark of yours can burn.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "beerus_10",
                text = "Marvelous focus. Remember, true mastery looks effortless only because you refused to slack when it counted.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "beerus_11",
                text = "Hakai to doubt, Hakai to procrastination, Hakai to weakness. Erase every distraction and claim the day.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "beerus_12",
                text = "Power respects precision. Don't rush, don't whine — simply execute your routine with cold, royal perfection.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "beerus_13",
                text = "If you want results beyond ordinary mortals, stop living by ordinary habits. Elevate your standard at once.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "beerus_14",
                text = "Even a God of Destruction respects absolute follow-through. Prove your resolve with action, not empty promises.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "beerus_15",
                text = "Laziness is beneath you, and frankly, it bores me. Stand up, sharpen your aura, and complete what you swore to do.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "beerus_16",
                text = "Greatness is a feast served only to the relentless. Put in the work now, and savor the victory later.",
                tier = DialogueTier.CORE
            )
        ),

        DbzCharacter.MASTER_ROSHI to listOf(
            OfflineDbzDialogue(
                id = "roshi_01",
                text = "Heh, even the mightiest oak started by pushing through cold dirt. Don't overthink it — just move well, eat well, and begin today.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "roshi_02",
                text = "A heavy shell feels impossible only while you're staring at it. Strap it on, take one steady step, and watch your strength wake up.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "roshi_03",
                text = "Youth is wasted on waiting for the perfect mood. Show up with a humble heart and let today's effort speak for itself.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "roshi_04",
                text = "Work hard, study well, and eat and sleep plenty — that is the Turtle Hermit way. Start by honoring just one promise today.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "roshi_05",
                text = "You don't need a miracle, kid — you need rhythm. One honest session today beats a hundred grand plans tomorrow.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "roshi_06",
                text = "Ho ho, look at that steady discipline! You're building real roots now — keep watering them every single day.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "roshi_07",
                text = "Now that is true martial artistry! Not flashy for a moment, but unshakable day after day. Keep going, student.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "roshi_08",
                text = "Your mind and body are finally moving as one. Stay humble, rest well, and carry this calm fire into tomorrow.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "roshi_09",
                text = "Haha, you're making this old hermit proud! Remember, true masters never stop sharpening the basics.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "roshi_10",
                text = "Momentum is a precious gift — protect it with patience, focus, and one more clean checkmark today.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "roshi_11",
                text = "There is always someone stronger out there, so train not to boast, but to keep growing wiser and tougher every dawn.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "roshi_12",
                text = "True strength isn't loud thunder; it's the quiet discipline you practice when the room is empty and your legs are heavy.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "roshi_13",
                text = "Master your breath, master your routine, and soon nothing in this world can shake your balance.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "roshi_14",
                text = "Small bricks laid faithfully every day build a fortress no storm can topple. Lay today's brick with pride.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "roshi_15",
                text = "Don't chase shortcuts — shortcuts only steal the strength the journey was meant to give you.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "roshi_16",
                text = "Move well, learn well, play well, eat well, rest well. Keep your spirit light and your commitment iron-clad!",
                tier = DialogueTier.CORE
            )
        ),

        DbzCharacter.TIEN to listOf(
            OfflineDbzDialogue(
                id = "tien_01",
                text = "Silence the noise and return to your training. Talent fades fast, but ruthless daily discipline never betrays you.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "tien_02",
                text = "Your mind is wandering because your hands are idle. Lock your third eye on the mission and complete today's work.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "tien_03",
                text = "No one is coming to rescue your consistency. Stand firm, breathe deep, and earn back your momentum right now.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "tien_04",
                text = "Doubt disappears the moment action begins. Stop calculating how hard it looks and strike the task head-on.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "tien_05",
                text = "Weakness thrives on hesitation. Cut through it cleanly and finish every single habit you committed to.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "tien_06",
                text = "Clean execution. Your focus is steady and your resolve is holding — now keep sharpening the blade without distraction.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "tien_07",
                text = "You are outworking yesterday with quiet precision. Stay disciplined; consistency like this bends fate itself.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "tien_08",
                text = "Impressive control. Most quit the second comfort calls, yet here you stand — keep pressing forward.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "tien_09",
                text = "Your routine has become a fortress. Guard it fiercely and raise the bar one notch higher today.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "tien_10",
                text = "Strength built in silence lasts the longest. Maintain this cadence and let your results do all the talking.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "tien_11",
                text = "Outwork talent, outlast doubt, and never miss twice. Pure willpower will carry you where luck never could.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "tien_12",
                text = "Train in the shadows with zero applause, and you'll remain unbreakable when the real test arrives.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "tien_13",
                text = "A focused strike beats a thousand scattered blows. Pick your top priority and conquer it completely.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "tien_14",
                text = "Pain is temporary, distraction is optional, and mastery is earned one disciplined repetition at a time.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "tien_15",
                text = "Do not negotiate with fatigue. Control your breath, steady your stance, and finish what you began.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "tien_16",
                text = "Every check on this tracker is proof that your will rules your body — never let it be the other way around.",
                tier = DialogueTier.CORE
            )
        ),

        DbzCharacter.JIREN to listOf(
            OfflineDbzDialogue(
                id = "jiren_01",
                text = "Excuses are meaningless. Weakness is a choice — stand up and prove you are more than empty words.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "jiren_02",
                text = "You hesitate, so you stay weak. Silence your doubts and complete the task before you.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "jiren_03",
                text = "Strength does not listen to complaints. Only relentless action commands respect — begin now.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "jiren_04",
                text = "Trust nothing except your own discipline. Break your stagnation today, or remain ordinary forever.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "jiren_05",
                text = "Fatigue is irrelevant. Finish your duty, or admit you never truly wanted strength.",
                tier = DialogueTier.IGNITE
            ),
            OfflineDbzDialogue(
                id = "jiren_06",
                text = "Good. Your resolve is hardening — do not falter now, or all this effort means nothing.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "jiren_07",
                text = "You are beginning to understand true power. Keep pushing in silence until nothing can move you.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "jiren_08",
                text = "Consistency is the foundation of absolute strength. Hold this line and surpass your previous ceiling.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "jiren_09",
                text = "Impressive endurance. Most break long before this point — continue, and become untouchable.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "jiren_10",
                text = "Your power grows because you refused to yield. Maintain absolute focus and crush today.",
                tier = DialogueTier.MOMENTUM
            ),
            OfflineDbzDialogue(
                id = "jiren_11",
                text = "Strength is absolute. Everything else is noise — put your head down and build it daily.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "jiren_12",
                text = "The past cannot stop you unless you surrender to it. Stand immovable and conquer this day.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "jiren_13",
                text = "Real warriors need no applause, no comfort, and no second chances. Only results matter.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "jiren_14",
                text = "When your body says stop, your will decides who you truly are. Never yield.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "jiren_15",
                text = "Discipline is forged alone in the fire. Endure the weight and rise stronger than before.",
                tier = DialogueTier.CORE
            ),
            OfflineDbzDialogue(
                id = "jiren_16",
                text = "Shatter your limits in silence. Let your unbreakable consistency speak louder than any boast.",
                tier = DialogueTier.CORE
            )
        )
    )

    fun allFor(character: DbzCharacter): List<OfflineDbzDialogue> =
        dialoguesByCharacter[character].orEmpty()

    fun findById(character: DbzCharacter, id: String): OfflineDbzDialogue? =
        dialoguesByCharacter[character]?.firstOrNull { it.id == id }
}
