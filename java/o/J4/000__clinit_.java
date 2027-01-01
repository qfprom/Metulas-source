// FRAGMENT
// Static tables of the shell: panel sizes, the eight menu versions, settings, keyboards, avatar lists.
// Suggested name: static initialiser of Shell. Names of the tables are in decomp/FIELDS.md.
static {
    // PANEL_W: width of panel 0..7
    I9 = new int[] {1024, 1440, 1920, 1280, 1920, 1920, 960, 680};
    // PANEL_H: height of panel 0..7
    J9 = new int[] {1024, 420, 1280, 624, 1280, 1280, 176, 188};
    // PANEL_METRES: width of panel 0..7 in metres
    K9 = new float[] {0.9f, 1.2f, 1.6f, 0.92f, 1.6f, 1.6f, 0.62f, 0.56f};
    // WINDOW_PANELS: panels of the three windows
    L9 = new int[] {2, 4, 5};
    // MENU_VERSIONS: menu versions: number, long name, short name, description
    M9 = new z4[] {
            new z4(0, "v44 Classic (2022)", "v44 (Classic)", "Dark charcoal UI \u00b7 Bottom window bar \u00b7 Classic dock & v44 sounds"),
            new z4(1, "v57 Meta Quest (2023)", "v57 (Meta Quest)", "Slate-teal QDS \u00b7 Top window bar \u00b7 Optimistic font & v57 firmware assets"),
            new z4(2, "v17 Oculus Quest (2020)", "v17 (Oculus Quest)", "AnytimeUI v2 \u00b7 Compact dock with battery dots \u00b7 Real v17 firmware sounds"),
            new z4(3, "v1 Oculus Quest (2019)", "v1 (Launch 2019)", "Original 2019 curved 2-row dock \u00b7 3-panel Browser \u00b7 Square Library & 2019 sounds"),
            new z4(4, "Home 1.0 (2016\u20132017)", "Home 1.0 (2016)", "Rift CV1 & Gear VR \u00b7 Official 2016 Home \u00b7 3-circle floor dock & 2016 sounds"),
            new z4(5, "Rift Core 2.0 (2018)", "Rift Core 2.0", "Oculus Dash curved belt \u00b7 Blue Rift hands \u00b7 White Void & Rift Home 2.0"),
            new z4(6, "SteamVR 2.0 (SteamOS VR)", "SteamVR 2.0", "Curved SteamVR 2.0 dashboard \u00b7 SteamVR Aurora Home \u00b7 Native Quest games"),
            new z4(7, "v50 Meta Quest (2023)", "v50 (Meta Quest)", "Classic layout and bottom window bar \u00b7 Round buttons \u00b7 v57 teal colours")
        };
    // MENU_VERSION_ORDER: order on the version page
    N9 = new int[] {0, 7, 1, 2, 3}; // LEFT OUT: 4 Home 1.0, 5 Rift, 6 Steam
    // REFRESH_RATES: refresh rates in Hz, index 0 = default 90
    O9 = new float[] {90.0f, 72.0f, 80.0f, 90.0f, 120.0f};
    // DESKTOP_SHORTCUTS: {id, name, icon number, page}
    P9 = new Object[][] {
            {Integer.valueOf(101), "Desktop", Integer.valueOf(15), D4.l}, {Integer.valueOf(102), "Browser", Integer.valueOf(0), D4.l},
            {Integer.valueOf(103), "Party", Integer.valueOf(0), D4.n}, {Integer.valueOf(104), "Metulas", Integer.valueOf(0), D4.c},
            {Integer.valueOf(105), "Store", Integer.valueOf(0), D4.o}
        };
    // AUTO_SLEEP_SECONDS: choices of the auto sleep time
    Q9 = new int[] {15, 60, 180, 900, 14400};
    // APP_GRADIENTS: two colours per app tile without picture, v44
    R9 = new int[][] {
            {0xFFC9940D, 0xFFB55211}, {0xFFC09ADA, 0xFF356EC7}, {0xFF519EB7, 0xFF2A62B4}, {0xFF6EB89D, 0xFF276EC2}, {0xFFAAA850, 0xFF3B8C80},
            {0xFF7BB051, 0xFF078597}, {0xFFD37BB0, 0xFFBD3A3A}, {0xFFCF7D1C, 0xFFB535A0}, {0xFFD37E9D, 0xFF5543C0}
        };
    // APP_GRADIENTS_V57: the same for v57
    S9 = new int[][] {
            {0xFFD08704, 0xFFC85D00}, {0xFF7B8EF0, 0xFF2858DC}, {0xFF2F98B5, 0xFF066DBA}, {0xFF42B0A5, 0xFF0181BE}, {0xFF9AD44A, 0xFF23967E},
            {0xFF4AA85A, 0xFF009288}, {0xFFD972A7, 0xFFCE3B4B}, {0xFFE87C33, 0xFFC02CA0}, {0xFFC572A6, 0xFF7C53BD}
        };
    // DOCK_ICONS: icon names of folders and pages
    T9 = new String[] {
            "store_filled_24", "internet_filled_24", "explore_filled_24", "file_filled_24", "view_gallery_filled_24", "settings_filled_24",
            "share_filled_24", "tv_filled_24", "friends_filled_24"
        };
    // AVATAR_GRADIENTS: two colours per profile colour
    U9 = new int[][] {{0xFFF0A040, 0xFF8A3FD8}, {0xFF317CF2, 0xFF024ABE}, {0xFF6BE467, 0xFF098044}, {0xFFFF5B5B, 0xFFB01717}, {0xFFD37BB0, 0xFF5543C0}, {0xFF519EB7, 0xFF2A62B4}};
    // ENV_NAMES: names of the 12 built-in environments
    V9 = new String[] {
            "Winter Lodge", "Desert Terrace", "Bubbles", "Ryokan Retreat", "Quest Dome", "Space Station", "Cyber City", "Oculus Home 1.0 (2016)",
            "Rift Core 2.0 Void", "Oculus Rift Home 2.0", "Rift Movie Lounge", "SteamVR Aurora"
        };
    // LIBRARY_FILTERS: library filters (Y1)
    W9 = new String[] {"All", "Oculus apps", "Installed", "Not installed", "Unknown Sources"};
    // LIBRARY_SORTS: library sorts (Z1)
    X9 = new String[] {"Recent", "Name"};
    // DOCK_FOLDERS: {id, name, icon number, package names}
    Y9 = new z4[] {
            new z4("explore", "Explore", 2, new String[] {"com.oculus.explore"}), new z4("store", "Store", 0, new String[] {"com.oculus.store"}),
            new z4("people", "People", 8, new String[] {"com.oculus.socialplatform"}), new z4("share", "Sharing", 6, new String[0])
        };
    // ignoreFocusUntilMs: wall time until which a permission window may take the focus
    aa = 0L;
    // permissionShownMs: wall time at which the permission window opened
    ba = 0L;
    // ENV_IDS: folder names of V9 in assets/env
    ca = new String[] {"winterlodge", "desert", "bubbles", "ryokan", "dome", "spacestation", "cybercity", "home1", "rift_void", "rift_home", "rift_theater", "steamvr_aurora"};
    // VRSHELL_PID: finds the process number of com.oculus.vrshell in a log line
    da = Pattern.compile("ProcessRecord\\{[0-9a-f]+ (\\d+):com\\.oculus\\.vrshell/");
    // TIMEZONE_IDS: time zones, "" = system
    ea = new String[] {
            "", "UTC", "America/New_York", "America/Chicago", "America/Denver", "America/Los_Angeles", "America/Sao_Paulo", "Europe/London",
            "Europe/Berlin", "Europe/Paris", "Europe/Moscow", "Asia/Dubai", "Asia/Kolkata", "Asia/Shanghai", "Asia/Tokyo", "Asia/Seoul",
            "Australia/Sydney", "Pacific/Auckland"
        };
    // TIMEZONE_NAMES: names of ea
    fa = new String[] {
            "System Default", "UTC (GMT+0)", "Eastern Time (New York)", "Central Time (Chicago)", "Mountain Time (Denver)", "Pacific Time (Los Angeles)",
            "Brasilia (Sao Paulo)", "London (GMT/BST)", "Central Europe (Berlin)", "Paris (CET/CEST)", "Moscow (MSK)", "Dubai (GST)", "India (IST)",
            "China (CST)", "Japan (JST)", "Korea (KST)", "Sydney (AEST)", "Auckland (NZST)"
        };
    // MONTHS: month names
    ga = new String[] {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
    // WEEKDAYS: weekday letters, Sunday first
    ha = new String[] {"S", "M", "T", "W", "T", "F", "S"};
    // RIFT_APPS: Rift only: built-in apps
    ia = new String[][] {
            {"worlds", "Oculus Home", "Your customizable 3D Rift Home 2.0 environment (Cafe, Theater & Void).", "Oculus \u00b7 Home 2.0", "Free"},
            {
            "first_contact", "Oculus First Contact", "Step into a retro-futuristic trailer and interact with your robot companion with Touch.",
            "Oculus Studios \u00b7 Touch", "Free"
        },
            {
            "dreamdeck", "Oculus Dreamdeck", "Experience iconic Rift VR vignettes from a towering dinosaur to a futuristic skyline.",
            "Oculus Studios \u00b7 Rift", "Free"
        },
            {"touch_basics", "Oculus Touch Basics", "Learn intuitive hand presence, gripping, pointing, and gestures in VR.", "Oculus \u00b7 Tutorial", "Free"},
            {"first_steps", "Oculus First Steps", "Play with rockets, blocks, paper planes, and dancing robots in VR.", "Oculus Studios \u00b7 Touch", "Free"},
            {
            "oculus_desktop", "Oculus Virtual Desktop", "Pull out curved virtual desktop windows, browse the web, and pin panels in VR.",
            "Oculus \u00b7 Core 2.0", "Included"
        },
            {"store", "Oculus Store", "Discover VR games, experiences, and apps for Oculus Rift.", "Oculus \u00b7 Store", "Included"}
        };
    // SETTINGS_V44: settings categories {title, subtitle, icon, id}
    ja = new String[][] {
            {"System", "Display, Voice Commands, Power", "oculus_filled_48", "system"}, {"Wi-Fi", "", "wifi_on_filled_24", "wifi"},
            {"Guardian", "Boundary, Passthrough", "guardian_filled_24", "guardian"},
            {"Personalization", "Virtual Environment", "edit_filled_24", "personal"}, {"Storage", "", "storage_filled_24", "storage"},
            {"Apps", "App Permissions", "apps_filled_48", "apps"},
            {"Notifications", "Phone Notifications, Do Not Disturb", "notifications_filled_24", "notifications"},
            {"Accounts", "Add Account, App Sharing", "friends_filled_24", "accounts"},
            {"Hands and Controllers", "Hand Tracking, controller options", "hand_tracking_filled_24", "hands"},
            {"Accessibility", "Color Correction, Text Size", "accessibility_filled_24", "access"},
            {"Privacy", "Activity, Friends List", "privacy_filled_24", "privacy"},
            {"Security", "Unlock pattern for headset and passwords", "lock_filled_24", "security"},
            {"Experimental", "Features in development", "experiments_filled_24", "experimental"}
        };
    // SETTINGS_V57: settings categories {title, subtitle, icon, category, sub page}
    ka = new String[][] {
            {"System", "Display, Voice Commands, Power", "meta_filled_24", "0", "0"},
            {"Physical Space", "Boundary, Passthrough, Space setup", "guardian_filled_24", "2", "0"}, {"Wi-Fi", "", "wifi_on_filled_24", "1", "0"},
            {"Personalization", "Virtual environment", "edit_filled_24", "3", "0"}, {"Storage", "", "storage_filled_24", "4", "0"},
            {"Apps", "App Permissions", "apps_filled_24", "5", "0"}, {"Notifications", "Do Not Disturb", "notifications_filled_24", "6", "0"},
            {"Accounts", "Add Account, App Sharing", "three_people_filled_24", "7", "0"},
            {"Devices", "Bluetooth, Keyboard, Mouse, Gamep..", "devices_filled_24", "8", "0"},
            {"Movement tracking", "Hand Tracking", "movement_tracking_on_filled_24", "8", "1"},
            {"Accessibility", "Color correction, Text size", "accessibility_filled_24", "9", "0"},
            {"Privacy and Safety", "Audience and Visibility, Social Conne..", "privacy_filled_24", "10", "0"},
            {"Security", "Unlock passcode for headset and pa..", "lock_filled_24", "11", "0"},
            {"Experimental", "Features in development", "experiments_filled_24", "12", "0"},
            {"Accounts Center", "Manage your connected experiences..", "$meta_brand", "7", "0"},
            {"Help", "FAQs, Tutorials, Release Notes", "question_filled_24", "0", "8"}
        };
    // SETTINGS_PAGES: sub pages per category; line codes H header, I info, T switch, C choice, S slider, A action, D text, X own drawing
    la = new G4[][] {
            {
            new G4("Display", "display_mode_filled_24", new String[] {"X|display"}),
            new G4("Sound", "volume_on_filled_24", new String[] {
            "S|Volume||volume", "S|Audio Balance||balance", "T|Notification Sound|Play a sound when you receive a new notification|notif_sound|1",
            "T|Environment Sounds|Play the background sound of your home environment|env_sounds|1",
            "T|Hover Sounds|Play a tick when the pointer moves over a button|hover_sounds|1",
            "T|Startup Sound|Play the startup chime with the boot screen|boot_sound|1", "T|Mono Audio|Combine channels when playing audio|mono_audio|0"
        }),
            new G4("Camera", "camera_filled_24", new String[] {
            "H|General", "T|Include Mic Audio|Record microphone audio by default whenever you record video (v57)|cap_mic_audio|1",
            "T|Video Capture Indicator|Show a red dot when casting or recording|cap_indicator|1",
            "C|Left/Right Eye Selection|Choose which eye\'s perspective is captured.|cap_eye|Left Eye;Right Eye|0", "H|Video",
            "C|Video Compression Quality|Choose a default bit rate for videos. Higher bit rate will improve video quality.|cap_bitrate|5 mbps;10 mbps;15 mbps;20 mbps|1",
            "C|Frame Rate|Choose a default frame rate. Higher frame rates can reduce app performance.|cap_fps|24 fps (variable);36 fps (variable)|1",
            "C|Aspect Ratio|Choose a default format and resolution for photos and videos.|cap_aspect|Landscape (1920 x 1080 px);Square (1024 x 1024 px);Portrait (1080 x 1920 px)|0"
        }),
            new G4("Date & time", "update_filled_24", new String[] {"X|datetime"}),
            new G4("Language and Region", "world_filled_24", new String[] {"I|Language|$lang", "I|Region|$region", "A|Change Language & Region|Open Android system language and region settings|Open|lang_settings"}),
            new G4("Power", "power_filled_24", new String[] {"X|power"}), new G4("Software Update", "update_filled_24", new String[] {"X|update"}),
            new G4("About", "info_filled_24", new String[] {
            "H|Device", "I|Headset|$model", "I|Version|$version", "I|OS Version|$os", "I|Runtime Version|$runtime", "H|Network", "I|Wi-Fi|$wifi",
            "I|IP Address|$ip", "H|Legal and Safety", "A|Privacy Policy||Open|url:https://www.oculus.com/legal/privacy-policy/",
            "A|Terms of Service||Open|url:https://www.oculus.com/legal/terms-of-service/", "I|Made by|Stormie (s.edits.storm on TikTok)",
            "I|Metulas|A v44 home for Quest 2, Quest 3 and Quest 3S"
        }),
            new G4("Tips and Support", "tips_filled_24", new String[] {
            "A|Support|Get help with your headset, apps and account|Open|url:https://support.oculus.com/",
            "A|Tips|Learn how to get around your home|Open|explore",
            "A|Health & Safety|Read the health and safety warnings|Open|url:https://www.oculus.com/safety-center/"
        })
        },
            {new G4("Wi-Fi", "wifi_on_filled_24", new String[] {"X|wifi"})},
            {
            new G4("General", "guardian_filled_24", new String[] {
            "I|Boundary|$gmode", "A|Set Up Guardian|Roomscale or Stationary|Set Up|guardian", "S|Boundary Sensitivity||guard_sens",
            "D|A lower boundary sensitivity means you\u2019ll be alerted less when moving faster and closer to a boundary edge. This may increase your risk of injury or damage.",
            "C|Boundary Color|Choose the color of your boundary|guard_color|Default;Purple;Yellow;Teal|0",
            "A|Clear Guardian History|Remove the boundary you drew in Metulas|Clear|guardian_clear",
            "A|Headset Boundary|Open the setup of the headset\u2019s own boundary|Open|guardian_meta",
            "T|Passthrough|See your room through the headset cameras|$pt|0",
            "T|Greyscale Passthrough|Use classic black-and-white Quest 2 passthrough|pt_grey|0",
            "T|Boundaryless Mixed Reality|Automatically suppress boundary warnings in supported passthrough & MR experiences (v57)|boundaryless_mr|1",
            "T|No Boundary|Nothing warns you about walls. The headset\u2019s own boundary is off in Metulas too. Games use it from their next start.|no_boundary|0" // not in the original
        })
        },
            {
            new G4("Virtual Environment", "environment_filled_24", new String[] {"X|env"}),
            new G4("Menu Version", "desktop_filled_24", new String[] {"X|menu_ver"}),
            new G4("Avatar & Mirror", "fb_avatar_filled_24", new String[] {
            "T|Avatar & Home Mirror|Show your Meta Avatar on your body and in the Home environment mirror|show_home_mirror|0",
            "T|Hide Home Mirror|Hide the mirror in your home (your avatar stays visible on your body)|hide_mirror_glass|0",
            "A|Personalize Avatar|Open the Meta Avatar editor to choose your avatar|Edit Avatar|open_avatar"
        }),
            new G4("App Library", "apps_filled_48", new String[] {
            "H|Change Default Filter Preferences", "C|Sort By||lib_sort_def|Recent;Name|0", "C|Filter By||lib_filter_def|All;Oculus apps;Installed|0",
            "A|Reset Filter Preferences|Reset to default, displaying all apps and sorted by most recent|Reset|lib_reset"
        }),
            new G4("Display Theme", "display_mode_filled_24", new String[] {"X|theme"}),
            new G4("Controllers", "touch_2_right_filled_24", new String[] {
            "C|Controller Model|Choose which Oculus or Meta Quest controller model appears in VR|ctrl_model|Quest 2 (White);Quest 1 (Black);Quest 3 / 3S (Touch Plus);Quest Pro (Touch Pro);Rift CV1 (Touch);Oculus Go|0"
        }),
            new G4("Text", "font_scaling_filled_24", new String[] {
            "C|Text Size|Change the text size for the universal menu and supported Meta Quest apps|text_size|Small;Medium (Default);Large;Extra Large;Largest|1",
            "T|Bold Text|Make text in the menus heavier and easier to read|bold_text|0"
        })
        },
            {new G4("This Headset", "storage_filled_24", new String[] {"X|storage"})},
            {new G4("Installed Apps", "apps_filled_48", new String[] {"X|apps"}), new G4("Permissions", "lock_filled_24", new String[] {"X|perm"})},
            {
            new G4("Notifications", "notifications_filled_24", new String[] {"T|Do Not Disturb|Mute all notifications in VR|$dnd|0", "T|Notification Sound|Play a sound when you receive a new notification|notif_sound|1"}),
            new G4("Apps", "apps_filled_48", new String[] {"X|notif_apps"})
        },
            {new G4("This Headset", "headset_filled_24", new String[] {"X|accounts"})},
            {
            new G4("Controllers", "touch_2_right_filled_24", new String[] {
            "I|Left Controller|$lbat", "I|Right Controller|$rbat", "S|Vibration Intensity||haptics",
            "T|Meta Button Opens Metulas|Press the Meta button to open or close the Metulas menu, also in apps opened from Metulas. The headset\'s own menu may flash for a moment.|meta_remap|1"
        }),
            new G4("Hands", "hand_tracking_filled_24", new String[] {
            "T|Hand Tracking|Use your hands as controllers. Put the controllers down and your hands are used automatically.|hand_tracking|1",
            "T|Direct Touch (Tablet Mode)|Physically reach out and touch buttons, scroll lists, and type directly with your fingers in Near view (v57).|direct_touch|1",
            "T|Fast Motion Mode (Hand Tracking 2.2)|Lower latency hand tracking for rapid gestures and typing (v57).|fast_hand_tracking|1"
        })
        },
            {
            new G4("Vision", "eye_tracking_on_filled_24", new String[] {"X|vision"}),
            new G4("Hearing", "volume_on_filled_24", new String[] {
            "T|Mono Audio|Combine left and right audio channels into a single mono stream|mono_audio|0", "S|Audio Balance||balance",
            "T|Live Captions|Show captions for notifications, calls, and system announcements|live_captions|0",
            "A|System Caption Preferences|Open Android system captioning settings|Open|caption_settings"
        }),
            new G4("Mobility", "accessibility_filled_24", new String[] {
            "T|Adjust Height|Raise your height in VR by 40 cm for comfortable seated use|adjust_height|0", "S|World Scale||world_scale",
            "T|Switch Meta & Menu Buttons|Swap controller Menu and Back button actions|swap_menu_buttons|0",
            "T|Swap Thumbsticks|Switch left and right controller thumbsticks for scrolling and navigation|swap_thumbsticks|0",
            "C|Dominant Hand|Prioritize a preferred hand for pointing and interaction|dominant_hand|Automatic;Right Hand;Left Hand|0",
            "T|Voice Commands|Use voice input in search bars, Store, and Browser|voice_commands|1"
        })
        },
            {
            new G4("Captures", "camera_filled_24", new String[] {"D|Photos and videos you take stay on this headset in the Oculus folders (Oculus/Screenshots and Oculus/VideoShots).", "I|Account|$account"})
        },
            {new G4("Permissions", "lock_filled_24", new String[] {"X|perm"})},
            {new G4("Features", "experiments_filled_24", new String[] {"X|exp_features"}), new G4("Games", "apps_filled_24", new String[] {"X|inside"})}
        };
    // QUICK_REPLIES: chat quick replies
    ma = new String[] {"Hey!", "Are you around?", "Up for a game?", "Hang out in VR?", "Join me in VR", "Let\'s start a party!", "Let\'s go!"};
    // REACTIONS: chat reactions
    na = new String[] {"\u2764", "\ud83d\ude06", "\ud83d\ude2e", "\ud83d\ude22", "\ud83d\ude20", "\ud83d\udc4d", "\ud83d\udc4e"};
    // AVATAR_CATEGORIES: categories of the avatar
    oa = new String[] {
            "Body", "Skin Tone", "Hair", "Face Shape", "Face Markings", "Face Lines", "Eyes", "Eyebrows", "Eyelashes", "Nose", "Mouth", "Facial Hair",
            "Avatar Presets", "Rotate View"
        };
    // AVATAR_STYLE_CATEGORIES: categories of clothes and presets
    pa = new String[] {"Outfits", "Outfit Color", "Eyewear", "Avatar Presets", "Profile Photo", "Rotate View"};
    // AVATAR_IDS_A: avatar ids, first group
    qa = new int[] {0, 10, 13, 18, 23, 24, 25, 30};
    // AVATAR_IDS_B: avatar ids, second group
    ra = new int[] {5, 8, 12, 23, 31};
    // SKIN_COLORS: skin colours, 0 = original
    sa = new int[] {
            0, 0xFFF5D6C2, 0xFFEDC4A6, 0xFFE3B28C, 0xFFD6A178, 0xFFC78F66, 0xFFB87D57, 0xFFA36B47, 0xFF8F593B, 0xFF7A4A30, 0xFF633B26, 0xFF4F2E1F,
            0xFF3D2417, 0xFFDEBAA0, 0xFFBF9470, 0xFF946B4F
        };
    // HAIR_COLORS: hair colours
    ta = new int[] {0, 0xFF161618, 0xFF2E1E16, 0xFF52301E, 0xFF7D4222, 0xFFBD8F52, 0xFFDBD0B0, 0xFFB04022, 0xFF9E1E2B, 0xFF2858C8, 0xFF7234AD, 0xFFCC5894, 0xFFB8BCC6};
    // OUTFIT_COLORS: outfit colours
    ua = new int[] {0, 0xFF222428, 0xFF1E3058, 0xFF1A62D2, 0xFF25683A, 0xFF586230, 0xFFAE252A, 0xFFC25C20, 0xFFC89E30, 0xFFAE9E84, 0xFF6C307C, 0xFFCC5862, 0xFFDCDFE6};
    // EYE_COLORS: eye colours
    va = new int[] {0, 0xFF331C0F, 0xFF6B3D1C, 0xFF756129, 0xFFA87024, 0xFF2E75C7, 0xFF75B2E0, 0xFF338F57, 0xFF7A8A99, 0xFF7047AD};
    // BODY_NAMES: body types
    wa = new String[] {"Slim", "Lean", "Standard", "Athletic", "Broad", "Heroic"};
    // BODY_SCALES: scale of each body type
    xa = new float[] {0.86f, 0.93f, 1.0f, 1.05f, 1.1f, 1.15f};
    // FACE_NAMES: face shapes
    ya = new String[] {"Default", "Oval", "Round", "Square", "Heart", "Long", "Diamond", "Narrow", "Broad"};
    // BROW_NAMES: eyebrows
    za = new String[] {"Default", "High Arch", "Straight", "Thick", "Thin", "Raised", "Angled", "Soft", "Expressive"};
    // EYE_NAMES: eye shapes
    Aa = new String[] {"Default", "Large", "Almond", "Narrow", "Wide-Set", "Close-Set", "Round", "Bright", "Deep-Set"};
    // LASH_NAMES: eyelashes
    Ba = new String[] {"Default", "Subtle", "Full", "Long", "Dramatic", "None"};
    // NOSE_NAMES: noses
    Ca = new String[] {"Default", "Narrow", "Wide", "Button", "Long", "Upturned", "Prominent", "Broad"};
    // MOUTH_NAMES: mouths
    Da = new String[] {"Default", "Full Lips", "Thin Lips", "Wide Smile", "Small", "Warm Smile", "Soft Pout", "Classic"};
    // MARK_NAMES: face marks
    Ea = new String[] {"None", "Light Freckles", "Full Freckles", "Left Mark", "Right Mark", "Rosy Blush"};
    // LINE_NAMES: face lines
    Fa = new String[] {"None", "Smile Lines", "Forehead", "Under-Eye", "Mature"};
    // FACIAL_HAIR_NAMES: facial hair
    Ga = new String[] {"None", "Light Stubble", "Full Stubble", "Goatee", "Mustache"};
    // KEYS_LETTERS: v44/v50 letters; "main TAB second"; codes start with a section sign
    Ha = new String[][] {
            {"q\t1", "w\t2", "e\t3", "r\t4", "t\t5", "y\t6", "u\t7", "i\t8", "o\t9", "p\t0", "\u00a7BS"},
            {"\u00a7GAP19", "a\t@", "s\t#", "d\t$", "f\t&", "g\t*", "h\t(", "j\t)", "k\t\'", "l\t\"", "\u00a7ENTER85"},
            {"\u00a7SHIFT", "z\t%", "x\t-", "c\t+", "v\t=", "b\t/", "n\t;", "m\t:", ",\t!", ".\t?", "\u00a7SHIFT"},
            {"\u00a7MIC", "\u00a7SYM", "\u00a7EMOJI", "\u00a7SPACE5", "\u00a7LANG", "\u00a7SET", "\u00a7HIDE"}
        };
    // KEYS_URL: v44/v50 letters for an address
    Ia = new String[][] {
            {"q\t1", "w\t2", "e\t3", "r\t4", "t\t5", "y\t6", "u\t7", "i\t8", "o\t9", "p\t0", "\u00a7BS"},
            {"\u00a7GAP19", "a\t@", "s\t#", "d\t$", "f\t&", "g\t*", "h\t(", "j\t)", "k\t\'", "l\t\"", "\u00a7ENTER85"},
            {"\u00a7SHIFT", "z\t%", "x\t-", "c\t+", "v\t=", "b\t/", "n\t;", "m\t:", "/\t?", ".\t!", "\u00a7SHIFT"},
            {"\u00a7MIC", "\u00a7SYM", "\u00a7SPACE6", "\u00a7LANG", "\u00a7SET", "\u00a7HIDE"}
        };
    // KEYS_SYMBOLS: v44/v50 symbols
    Ja = new String[][] {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "\u00a7BS"},
            {"\u00a7GAP19", "@", "#", "$", "&", "*", "(", ")", "\'", "\"", "\u00a7ENTER80"},
            {"\u00a7SYM2", "%", "-", "+", "=", "/", ";", ":", "!", "?", "\\"}, {"\u00a7MIC", "\u00a7ABC", "_", "\u00a7SPACE5", ",", ".", "\u00a7HIDE"}
        };
    // KEYS_SYMBOLS2: second symbols, also v57
    Ka = new String[][] {
            {"~", "`", "\u00b7", "\u2022", "\u221a", "\u03c0", "\u00f7", "\u00d7", "\u00b6", "\u2206", "\u00a7BS"},
            {"\u00a7GAP19", "\u00a3", "\u00a2", "\u20ac", "\u00a5", "^", "\u00ba", "=", "{", "}", "\u00a7ENTER80"},
            {"\u00a7SYM", ",", "\u00bf", "\u00a1", "<", ">", "[", "]", "\u2014", "|", "\\"},
            {"\u00a7MIC", "\u00a7ABC", "_", "\u00a7SPACE5", ",", ".", "\u00a7HIDE"}
        };
    // KEYS_EMOJI: emoji, also v57
    La = new String[][] {
            {
            "\ud83d\ude00", "\ud83d\ude01", "\ud83d\ude02", "\ud83e\udd23", "\ud83d\ude03", "\ud83d\ude04", "\ud83d\ude05", "\ud83d\ude06",
            "\ud83d\ude09", "\ud83d\ude0a", "\u00a7BS"
        },
            {
            "\u00a7GAP19", "\ud83d\ude0b", "\ud83d\ude0e", "\ud83d\ude0d", "\ud83d\ude18", "\ud83d\ude17", "\ud83d\ude19", "\ud83d\ude1a",
            "\u263a\ufe0f", "\ud83d\ude42", "\u00a7ENTER85"
        },
            {
            "\ud83e\udd17", "\ud83e\udd14", "\ud83d\ude10", "\ud83d\ude11", "\ud83d\ude36", "\ud83d\ude44", "\ud83d\ude0f", "\ud83d\ude23",
            "\ud83d\ude25", "\ud83d\ude2e", "\ud83e\udd10"
        },
            {
            "\u00a7ABC", "\ud83d\ude2f", "\ud83d\ude2a", "\ud83d\ude2b", "\ud83d\ude34", "\ud83d\ude0c", "\ud83d\ude1b", "\ud83d\ude1c", "\ud83d\ude1d",
            "\ud83e\udd24", "\u00a7HIDE"
        }
        };
    // SUGGEST_WORDS: 369 words for the suggestions
    Ma = new String[] {
            "the", "and", "you", "that", "have", "for", "not", "with", "this", "but", "from", "they", "what", "when", "where", "which", "about", "there",
            "their", "would", "could", "should", "because", "people", "really", "hello", "hey", "help", "here", "home", "how", "happy", "headset",
            "hands", "horizon", "history", "http", "https", "game", "games", "gaming", "gamer", "gamechanger", "gamed", "gameplay", "google", "github",
            "good", "great", "going", "guest", "guardian", "meta", "metulas", "mirror", "menu", "music", "message", "messages", "mic", "microphone",
            "mode", "more", "movie", "movies", "moonrider", "quest", "quick", "quit", "quality", "question", "oculus", "online", "offline", "open",
            "okay", "over", "only", "other", "our", "out", "party", "play", "playing", "player", "players", "please", "photo", "photos", "password",
            "profile", "passthrough", "private", "people", "sidequest", "sidequestvr", "search", "settings", "screen", "share", "sharing", "store",
            "start", "stop", "stream", "sound", "sorry", "sure", "still", "some", "something", "applab", "app", "apps", "avatar", "avatars", "account",
            "accounts", "audio", "again", "already", "always", "around", "awesome", "browser", "back", "battery", "beat", "beatsaber", "best", "better",
            "black", "blue", "bright", "brightness", "button", "call", "calling", "camera", "cancel", "change", "chat", "chats", "check", "choose",
            "close", "come", "coming", "connect", "connected", "controller", "controllers", "cool", "create", "dark", "data", "delete", "device",
            "discord", "display", "done", "download", "downloads", "drop", "edit", "enable", "enabled", "enter", "environment", "everyone", "everything",
            "exit", "explore", "facebook", "fast", "file", "files", "filter", "find", "finish", "first", "fix", "fixed", "follow", "friend", "friends",
            "free", "full", "gorilla", "gorillatag", "grab", "green", "group", "instagram", "install", "installed", "internet", "invite", "itch",
            "itch.io", "join", "joining", "just", "keep", "keyboard", "know", "launch", "leave", "left", "let", "lets", "library", "light", "like",
            "link", "list", "live", "load", "loading", "login", "look", "looking", "love", "make", "making", "match", "maybe", "minecraft", "missing",
            "mod", "mods", "move", "mute", "muted", "mutuals", "name", "need", "new", "next", "nice", "night", "notification", "notifications", "now",
            "page", "permission", "permissions", "phone", "picture", "pinned", "point", "pointer", "power", "press", "ready", "record", "recording",
            "reddit", "refresh", "reinstall", "remember", "remove", "rename", "reset", "restart", "restore", "resume", "right", "room", "saber", "save",
            "saved", "say", "see", "select", "send", "server", "setup", "show", "sign", "signin", "signup", "sleep", "slow", "small", "smooth", "social",
            "software", "space", "speak", "speaking", "speed", "status", "stay", "switch", "system", "tab", "tabs", "tag", "take", "talk", "talking",
            "thanks", "thank", "theme", "then", "think", "time", "today", "together", "toggle", "tomorrow", "top", "touch", "tracking", "try", "turn",
            "twitch", "twitter", "type", "undo", "uninstall", "unlock", "update", "updated", "upload", "use", "user", "username", "users", "using",
            "version", "very", "video", "videos", "view", "virtual", "voice", "volume", "vr", "vrchat", "vrshell", "wait", "waiting", "wake", "want",
            "watch", "watching", "web", "website", "webxr", "welcome", "well", "wifi", "window", "windows", "work", "working", "world", "worlds", "yeah",
            "yes", "yesterday", "you", "your", "youtube", "youtube.com", "zero", "zoom"
        };
    // KEYS_V57_LETTERS: v57 letters
    Na = new String[][] {
            {"q\t1", "w\t2", "e\t3", "r\t4", "t\t5", "y\t6", "u\t7", "i\t8", "o\t9", "p\t0", "\u00a7BS"},
            {"\u00a7GAP24", "a\t@", "s\t#", "d\t$", "f\t%", "g\t&", "h\t-", "j\t+", "k\t(", "l\t)", "\u00a7ENTER"},
            {"\u00a7SHIFT", "z\t*", "x\t\"", "c\t\'", "v\t:", "b\t;", "n\t!", "m\t?", ",\t/", ".\t\\", "\u00a7SHIFTR"},
            {"\u00a7MIC", "\u00a7SYM", "\u00a7EMOJI", "\u00a7SPACE7", "\u00a7HIDE"}
        };
    // KEYS_V57_SYMBOLS: v57 symbols
    Oa = new String[][] {
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "\u00a7BS"}, {"\u00a7GAP24", "@", "#", "$", "_", "&", "-", "+", "(", ")", "\u00a7ENTER"},
            {"\u00a7SYM2", "*", "\"", "\'", ":", ";", "!", "?", "/", ".", "\u00a7SYM2"},
            {"\u00a7MIC", "\u00a7ABC", "\u00a7EMOJI", "\u00a7SPACE7", "\u00a7HIDE"}
        };
    // FILES_TABS: tabs of the files page
    Pa = new String[] {"Recent", "Media", "Downloads", "Synced"};
    // FILES_TAB_ICONS: icons of Pa
    Qa = new String[] {"time_filled_24", "my_media_filled_24", "download_filled_24", "sync_circle_filled_24"};
    // FILES_SORTS: sorts (M8)
    Ra = new String[] {"Newest", "Oldest", "Largest", "Smallest", "Name"};
    // FILES_FILTERS: filters (N8)
    Sa = new String[] {"All", "Photos", "Videos", "APKs", "Folders"};
}
