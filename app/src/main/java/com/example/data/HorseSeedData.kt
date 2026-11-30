package com.example.data

object HorseSeedData {

    val vibeCategories = listOf(
        "All Vibes",
        "Golden Hour",
        "Royal Dressage",
        "Chaos Gremlin",
        "Wild Spirit"
    )

    val lookingForOptions = listOf(
        "Sunset Gallops",
        "Long-Term Stablemate",
        "Carrot Buddy",
        "Pasture Romance"
    )

    fun defaultUserHorse(): UserHorseEntity = UserHorseEntity(
        id = 1,
        name = "Clover",
        ageYears = 5,
        breed = "Warmblood",
        heightHands = "16.1 hh",
        bio = "Looking for a stable relationship. Fluent in whinny, snort, and dramatic ear swivels. Bring honeycrisp apples.",
        favoriteTreat = "Honeycrisp Apples & Sugar Cubes",
        lookingFor = "Long-Term Stablemate",
        maxDistanceMiles = 25,
        avatarKey = "palomino",
        customPhotoUri = null
    )

    fun initialHorses(): List<HorseProfileEntity> = listOf(
        HorseProfileEntity(
            id = "barnaby",
            name = "Barnaby",
            ageYears = 6,
            breed = "Chestnut Thoroughbred",
            vibeCategory = "Golden Hour",
            heightHands = "16.3 hh",
            distanceMiles = 2,
            stableLocation = "Golden Oaks Stud",
            tagline = "Fast on the turf, slow to judge your mane.",
            bio = "Retired derby hopeful turned full-time sunrise model. Yes, the auburn mane is natural. Looking for someone who appreciates a dramatic wind-blown gallop and splitting a bucket of sweet feed.",
            promptOneQuestion = "My love language is…",
            promptOneAnswer = "Gentle withers scratches, crisp autumn air, and pretending I didn't hear the barn manager calling me in.",
            promptTwoQuestion = "Two truths and a neigh",
            promptTwoAnswer = "I've jumped a 4-foot hedge, I once ate an entire straw hat, and I definitely don't spook at plastic bags.",
            favoriteTreat = "Honeycrisp Apples",
            traitsCsv = "Sunrise Runner|Mane Model|Apple Connoisseur|Verified Fast",
            topSpeedMph = 43,
            jumpRating = 88,
            maneRating = 97,
            snackRating = 84,
            zodiacSign = "Leo",
            photoKey = "chestnut",
            verified = true,
            lookingFor = "Long-Term Stablemate",
            openingLine = "Neigh there! Pretty sure our hooves were meant to run in the same pasture.",
            swipeOrder = 1
        ),
        HorseProfileEntity(
            id = "clementine",
            name = "Clementine",
            ageYears = 5,
            breed = "Golden Palomino Mare",
            vibeCategory = "Golden Hour",
            heightHands = "15.2 hh",
            distanceMiles = 3,
            stableLocation = "Wildflower Hollow",
            tagline = "Braids, daisies, and cozy afternoon trail strolls.",
            bio = "Hopeless romantic with a soft spot for clover fields and polite stall neighbors. I spend 40 minutes getting my mane braided just to roll in fresh meadow grass five minutes later.",
            promptOneQuestion = "The way to win me over",
            promptOneAnswer = "Bring warm peppermint treats and let me lead on the scenic ridge trail.",
            promptTwoQuestion = "Green flags I look for",
            promptTwoAnswer = "Shares the sunny side of the salt lick and never hogs the water trough.",
            favoriteTreat = "Peppermint Stars",
            traitsCsv = "Wildflower Fan|Trail Romantic|Braided Mane|Sweet Soul",
            topSpeedMph = 32,
            jumpRating = 74,
            maneRating = 99,
            snackRating = 91,
            zodiacSign = "Libra",
            photoKey = "palomino",
            verified = true,
            lookingFor = "Pasture Romance",
            openingLine = "Oh hay! I saved you the sunniest patch of daisies in the east meadow.",
            swipeOrder = 2
        ),
        HorseProfileEntity(
            id = "obsidian",
            name = "Lord Obsidian",
            ageYears = 7,
            breed = "Jet-Black Friesian",
            vibeCategory = "Royal Dressage",
            heightHands = "17.0 hh",
            distanceMiles = 5,
            stableLocation = "Misty Moor Manor",
            tagline = "Brooding in the highland fog since 2019.",
            bio = "Reads gothic poetry at twilight. Looks intimidating in silhouettes, actually melts into a puddle if you scratch behind my ears. Strictly seeking deep soul connections and organic oat bran.",
            promptOneQuestion = "A life goal of mine",
            promptOneAnswer = "Starring in a dramatic slow-motion thunderstorm montage with my future stablemate.",
            promptTwoQuestion = "Unpopular stable opinion",
            promptTwoAnswer = "Trotting is merely walking with ambition. Extended canter or nothing.",
            favoriteTreat = "Molasses Oat Cookies",
            traitsCsv = "Highland Poet|Velvet Coat|Extended Trot|Secret Softie",
            topSpeedMph = 34,
            jumpRating = 79,
            maneRating = 100,
            snackRating = 72,
            zodiacSign = "Scorpio",
            photoKey = "friesian",
            verified = true,
            lookingFor = "Long-Term Stablemate",
            openingLine = "The mist parted, and there you were. Tell me—do you prefer moonlit trots or dramatic gazes?",
            swipeOrder = 3
        ),
        HorseProfileEntity(
            id = "pippin",
            name = "Pippin",
            ageYears = 4,
            breed = "Leopard Appaloosa",
            vibeCategory = "Chaos Gremlin",
            heightHands = "15.1 hh",
            distanceMiles = 1,
            stableLocation = "Cider Creek Farm",
            tagline = "Will lean over any fence for a crunchy snack.",
            bio = "Golden retriever trapped in a spotted horse body. Zero thoughts, maximum vibes. If you drop a carrot within three acres of me, I already know your exact GPS coordinates.",
            promptOneQuestion = "My most controversial opinion",
            promptOneAnswer = "Every fence is merely a polite suggestion if there's an orchard on the other side.",
            promptTwoQuestion = "Ideal first date",
            promptTwoAnswer = "Bobbing for Gala apples in the trough followed by chaotic zoomies at dusk.",
            favoriteTreat = "Literally Any Apple",
            traitsCsv = "Snack Radar|Fence Leaner|Spotty Charm|Pure Zoomies",
            topSpeedMph = 36,
            jumpRating = 82,
            maneRating = 76,
            snackRating = 100,
            zodiacSign = "Sagittarius",
            photoKey = "appaloosa",
            verified = true,
            lookingFor = "Carrot Buddy",
            openingLine = "MUNCH—sorry, had an apple in my mouth! Swipe right means we split the next orchard haul, right?",
            swipeOrder = 4
        ),
        HorseProfileEntity(
            id = "biscuit",
            name = "Biscuit",
            ageYears = 5,
            breed = "Miniature Shetland Pony",
            vibeCategory = "Chaos Gremlin",
            heightHands = "9.2 hh",
            distanceMiles = 4,
            stableLocation = "Bramble Patch Paddock",
            tagline = "9 hands tall. 100 hands of pure audacity.",
            bio = "Rockstar fringe, undefeated gate-latch hacker, and proud chaos icon. Don't let the fluffy silhouette fool you—I run the entire barn HOA. Swipe right if you can keep up with short legs and huge confidence.",
            promptOneQuestion = "My greatest talent",
            promptOneAnswer = "Opening supposedly 'pony-proof' double-bolt stall latches in under twelve seconds.",
            promptTwoQuestion = "Don't hate me if I…",
            promptTwoAnswer = "Walk straight underneath the paddock rail to come say hi to you.",
            favoriteTreat = "Cinnamon Sugar Cubes",
            traitsCsv = "Escape Artist|Rockstar Bangs|Pocket Rocket|Barn Boss",
            topSpeedMph = 24,
            jumpRating = 65,
            maneRating = 94,
            snackRating = 98,
            zodiacSign = "Aries",
            photoKey = "shetland",
            verified = false,
            lookingFor = "Carrot Buddy",
            openingLine = "Finally, someone with good taste! Meet me by the feed room—I already unlocked the latch.",
            swipeOrder = 5
        ),
        HorseProfileEntity(
            id = "pearl",
            name = "Duchess Pearl",
            ageYears = 6,
            breed = "Dapple Grey Andalusian",
            vibeCategory = "Royal Dressage",
            heightHands = "16.0 hh",
            distanceMiles = 7,
            stableLocation = "Orchard Crest Estate",
            tagline = "Classical dressage, silver sheen, impeccable manners.",
            bio = "Fluent in piaffe, passage, and subtle side-eye. I enjoy sunlit apple orchards, freshly brushed hooves, and refined banter. Please come groomed—mud puddles are strictly for Thursdays.",
            promptOneQuestion = "I'm overly competitive about",
            promptOneAnswer = "Having the cleanest silver coat in the paddock despite everyone else rolling in dirt.",
            promptTwoQuestion = "Best way to ask me out",
            promptTwoAnswer = "An invitation to a brisk morning canter followed by chilled pear slices.",
            favoriteTreat = "Organic Pear Slices",
            traitsCsv = "Dressage Pro|Silver Coat|High Standards|Orchard Royalty",
            topSpeedMph = 35,
            jumpRating = 86,
            maneRating = 98,
            snackRating = 78,
            zodiacSign = "Virgo",
            photoKey = "andalusian",
            verified = true,
            lookingFor = "Long-Term Stablemate",
            openingLine = "A refined choice, darling. Tell me—how is your dressage posture today?",
            swipeOrder = 6
        ),
        HorseProfileEntity(
            id = "maverick",
            name = "Maverick",
            ageYears = 8,
            breed = "Pinto Mustang",
            vibeCategory = "Wild Spirit",
            heightHands = "15.3 hh",
            distanceMiles = 11,
            stableLocation = "Red Mesa Ranch",
            tagline = "Canyon sunsets, dusty trails, zero fences.",
            bio = "Born under big western skies. Not much for indoor arenas—give me red rock ridges, wind in my mane, and a partner who isn't afraid of a little trail dust. Loyal for life once we click.",
            promptOneQuestion = "My ideal Sunday",
            promptOneAnswer = "Chasing the sunset across Red Mesa until the stars come out over the canyon.",
            promptTwoQuestion = "Something nobody expects",
            promptTwoAnswer = "I may look rugged, but I fall asleep immediately during hoof-oil spa sessions.",
            favoriteTreat = "Sweet Alfalfa Cubes",
            traitsCsv = "Canyon Runner|Free Spirit|Sunset Chaser|Loyal Heart",
            topSpeedMph = 41,
            jumpRating = 92,
            maneRating = 85,
            snackRating = 82,
            zodiacSign = "Aquarius",
            photoKey = "mustang",
            verified = true,
            lookingFor = "Sunset Gallops",
            openingLine = "Well howdy, partner. Ready to leave the paddock behind and catch the sunset?",
            swipeOrder = 7
        )
    )

    fun icebreakersFor(horse: HorseProfileEntity): List<String> = when (horse.id) {
        "barnaby" -> listOf(
            "Brought honeycrisp apples!",
            "Drop the mane care routine",
            "Race you to the north fence?"
        )
        "clementine" -> listOf(
            "Love the daisy braids!",
            "Peppermint treats on me?",
            "Sunset meadow stroll later?"
        )
        "obsidian" -> listOf(
            "10/10 highland moodiness",
            "Can I scratch behind your ears?",
            "Recite me a twilight poem"
        )
        "pippin" -> listOf(
            "I brought a whole bag of carrots",
            "Zoomies at dusk?",
            "Rate my apple-tossing form"
        )
        "biscuit" -> listOf(
            "Teach me your gate-latch tricks",
            "Iconic bangs, honestly",
            "Feed room heist tonight?"
        )
        "pearl" -> listOf(
            "Impeccable posture, Your Grace",
            "Organic pears in the orchard?",
            "Show me your best piaffe"
        )
        else -> listOf(
            "Canyon trail ride at sunset?",
            "Alfalfa cubes on the ridge?",
            "No fences, just vibes"
        )
    }

    fun generateHorseReply(horse: HorseProfileEntity, userMessage: String, turnCount: Int): String {
        val msg = userMessage.lowercase()

        // Keyword-aware witty equestrian reactions
        if (msg.contains("apple") || msg.contains("carrot") || msg.contains("treat") || msg.contains("sugar") || msg.contains("pear") || msg.contains("alfalfa")) {
            return when (horse.id) {
                "pippin" -> "WAIT DID YOU JUST SAY SNACKS?! *ears shoot straight forward* I am already trotting to the gate at 36 mph!!"
                "biscuit" -> "Now you're speaking my love language. Slip two under the bottom rail and I'm yours forever."
                "pearl" -> "Only if they're crisp and freshly washed, darling. *approves with a dignified nod*"
                "obsidian" -> "Ah… sweet offerings in the mist. Perhaps my brooding heart can be swayed after all."
                else -> "You had me at treats! *happy hoof stomp* Best match I've made all grazing season."
            }
        }
        if (msg.contains("mane") || msg.contains("bang") || msg.contains("braid") || msg.contains("hair") || msg.contains("coat")) {
            return when (horse.id) {
                "barnaby" -> "Flattered! Secret is morning dew, good genetics, and refusing to stand still when the wind hits just right."
                "clementine" -> "Aww thank you!! *tucks daisy shyly* Just promise you won't judge if I roll in clover right after."
                "biscuit" -> "They're called rockstar bangs and they take zero effort—pure pony charisma."
                "pearl" -> "Naturally luminous, thank you. A thorough curry comb session never hurts either."
                else -> "Ha, appreciate that! A little canyon breeze does wonders for the volume."
            }
        }
        if (msg.contains("gallop") || msg.contains("race") || msg.contains("run") || msg.contains("ride") || msg.contains("sunset") || msg.contains("walk") || msg.contains("stroll")) {
            return when (horse.id) {
                "barnaby" -> "Give you a three-length head start and I'll still beat you to the oak tree. Deal?"
                "maverick" -> "Sunset on Red Mesa sounds just right. No saddles, no fences—just open sky."
                "clementine" -> "A golden-hour trail walk sounds dreamy. We can stop whenever we spot good clover."
                "obsidian" -> "An extended twilight canter through the fog? Truly, you understand my soul."
                else -> "Say less!! *does three chaotic warm-up bucks in the paddock* Meet you at the pasture gate!"
            }
        }
        if (msg.contains("neigh") || msg.contains("whinny") || msg.contains("hay") || msg.contains("hey") || msg.contains("hi")) {
            return when (horse.id) {
                "obsidian" -> "*deep velvety nicker* Greetings, fellow wanderer of the pasture."
                "biscuit" -> "HAAAY! Look who finally trotted into my DMs!"
                "pearl" -> "Charmed, truly. *gentle aristocratic whinny* How is your paddock treating you today?"
                else -> "Haaaay right back at you! *enthusiastic ear perk* Best whinny I've gotten all week."
            }
        }

        // Character-specific rotating replies
        val pool = when (horse.id) {
            "barnaby" -> listOf(
                "Honestly, I only swiped right on two horses this week and you're already in the lead.",
                "*tosses auburn mane dramatically* So when are we scheduling our first sunrise gallop?",
                "Quick compatibility check: do you also pretend a fluttering leaf is a dragon? Asking for a friend."
            )
            "clementine" -> listOf(
                "You seem so sweet! I'd totally share the sunny corner of the meadow with you.",
                "*soft nicker* Do you prefer morning dew trails or lazy golden afternoon naps?",
                "Wait, are we already the cutest couple in the valley? Neigh-bors are gonna talk!"
            )
            "obsidian" -> listOf(
                "Most horses merely trot through life. I sense you gallop with purpose.",
                "*stares poetically at a distant cloud* …sorry, got distracted. Also yes, I would love ear scratches.",
                "If our pastures ever adjoin, I shall greet you each dawn with a solemn, resonant whinny."
            )
            "pippin" -> listOf(
                "Wait hold on I saw a butterfly—OKAY I'm back! Tell me your top 3 crunchy snacks!",
                "*leans dangerously far over the wooden fence* Is it true you're the coolest horse on Neigh?",
                "Not to be dramatic, but I think we're legally obligated to do synchronized zoomies now."
            )
            "biscuit" -> listOf(
                "Bold of you to match with the undisputed boss of Bramble Patch. I respect the bravery.",
                "Height is just a number in hands. Personality is measured in how many latches you can outsmart.",
                "Okay we're officially besties. Tonight at midnight we inspect the oat bin."
            )
            "pearl" -> listOf(
                "Refreshing to meet someone with genuine pasture sophistication.",
                "*delicate hoof tap* Tell me, do you lean toward morning dressage or afternoon orchard lounging?",
                "I rarely swipe right, darling, so do keep this charming momentum going."
            )
            else -> listOf(
                "Not big on small talk, partner, but you've got great energy. Ready for open trails?",
                "*relaxed snort* Best view in the county is from the west ridge right before dusk.",
                "You keep talking like that and I might actually stay inside one pasture for once."
            )
        }
        return pool[turnCount % pool.size]
    }
}
