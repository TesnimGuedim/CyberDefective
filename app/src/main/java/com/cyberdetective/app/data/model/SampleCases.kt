package com.cyberdetective.app.data.model

object SampleCases {
    fun getCases(): List<Case> = listOf(
        Case(
            id = "case_001",
            title = "The Suspicious Email",
            description = "A student received a strange email claiming they won a prize. Investigate!",
            story = "📧 INCOMING REPORT:\n\nAlex, a 15-year-old student, received an email from 'SchoolPrizes@freemailz.net' claiming they won a brand new laptop in a school contest they never entered.\n\nThe email says:\n\"Congratulations! You've been selected as the winner of our Annual School Technology Prize! Click the link below to claim your FREE laptop. You must act within 24 hours or your prize will be given to someone else!\"\n\nAlex is excited but something feels off. Your mission: Investigate this email and determine if it's legitimate or a phishing attempt.",
            difficulty = "Easy",
            category = "Phishing",
            xpReward = 50,
            coinReward = 10,
            clues = listOf(
                Clue("c1", "email", "Suspicious Email",
                    "From: SchoolPrizes@freemailz.net\nTo: alex.student@email.com\nSubject: 🎉 YOU WON! Claim Your FREE Laptop NOW!!!\n\nDear Lucky Winner,\n\nCongratulations!! You have been selected as the WINNER of our Annual School Technology Prize worth \$999!\n\nClick here to claim: http://free-prizes-4u.sketchy-site.com/claim\n\nYou MUST claim within 24 HOURS or lose your prize forever!\n\nBest regards,\nSchool Prize Committee",
                    "SchoolPrizes@freemailz.net", "Today 3:42 PM", true,
                    "Look carefully at the sender's email address and the link URL"),
                Clue("c2", "text", "School Website Check",
                    "You checked the school's official website and social media pages. There is NO mention of any 'Annual School Technology Prize' contest anywhere.",
                    "", "", true,
                    "Official sources don't mention this contest"),
                Clue("c3", "chat", "Chat with Friend",
                    "🧑 You: Hey, did you get an email about winning a laptop?\n👫 Friend: Yeah! I got the same email! So did Sara and Mike. Weird that we ALL won, right?\n🧑 You: That is suspicious...\n👫 Friend: My older brother said it looks like a scam. He said real contests don't ask you to click random links.",
                    "Friend", "Today 4:15 PM", true,
                    "Multiple people receiving the same 'winning' email is a major red flag")
            ),
            questions = listOf(
                Question("q1", "What is the first red flag in this email?",
                    listOf(
                        "The email uses a suspicious, non-school email address",
                        "The email was sent at 3:42 PM",
                        "The email mentions a laptop",
                        "The email is written in English"
                    ), 0, "The sender uses 'freemailz.net' instead of the school's official domain. Legitimate school communications come from official school email addresses.", "Phishing", 10),
                Question("q2", "Why is the '24 hour deadline' suspicious?",
                    listOf(
                        "Because 24 hours is too long",
                        "Scammers use urgency to pressure victims into acting without thinking",
                        "Because prizes are usually given immediately",
                        "Because emails usually don't have deadlines"
                    ), 1, "Creating false urgency is a classic social engineering technique. Scammers want you to act fast before you have time to think critically or verify the message.", "Social Engineering", 10),
                Question("q3", "What should Alex do with this email?",
                    listOf(
                        "Click the link to claim the prize",
                        "Forward it to friends so they can also win",
                        "Delete and report it as phishing, then tell an adult",
                        "Reply asking for more information"
                    ), 2, "The correct action is to delete the email, report it as phishing, and inform a trusted adult. Never click links in suspicious emails or reply to them.", "Phishing", 10),
                Question("q4", "What type of cyber attack is this?",
                    listOf(
                        "DDoS Attack",
                        "Phishing Attack",
                        "Brute Force Attack",
                        "Man-in-the-Middle Attack"
                    ), 1, "This is a phishing attack - a fraudulent attempt to obtain sensitive information by disguising as a trustworthy entity.", "Phishing", 10)
            ),
            badge = "first_case",
            orderIndex = 0
        ),

        Case(
            id = "case_002",
            title = "The Fake Friend Request",
            description = "Someone is catfishing students online. Track down the impersonator!",
            story = "👤 INCOMING REPORT:\n\nMultiple students have reported receiving friend requests from a profile claiming to be 'Coach Williams', the school's popular basketball coach.\n\nThe profile looks almost real - it has Coach Williams' photo and mentions the school. But something's wrong: the real Coach Williams says he doesn't have this social media account!\n\nThe fake profile has been messaging students, asking for their phone numbers and home addresses for a 'special basketball camp signup'.\n\nYour mission: Investigate this social engineering attack and protect the students.",
            difficulty = "Easy",
            category = "Social Engineering",
            xpReward = 60,
            coinReward = 15,
            clues = listOf(
                Clue("c1", "text", "Fake Profile Analysis",
                    "Profile: Coach_Williams_Official_2024\n📊 Account Details:\n• Created: 3 days ago\n• Friends: 12 (all students)\n• Posts: 2 (both copied from real school page)\n• Profile photo: Same as real Coach Williams' school ID photo\n• Bio: 'Basketball coach at Lincoln High. DM me for camp info!'",
                    "", "", true,
                    "Check the account creation date and friend count"),
                Clue("c2", "chat", "Suspicious Messages",
                    "🏀 Coach_Williams_Official: Hey! I'm organizing a special summer basketball camp. Only for select students!\n👤 Student: Oh cool Coach! How do I sign up?\n🏀 Coach_Williams_Official: Just send me your full name, phone number, home address, and parent's phone number. I'll add you to the list!\n👤 Student: Okay! Let me get that info...\n🏀 Coach_Williams_Official: Hurry! Only 5 spots left! Don't tell other students, this is exclusive 😉",
                    "Coach_Williams_Official", "Yesterday 8:30 PM", true,
                    "Why would a coach ask students to keep it secret?"),
                Clue("c3", "text", "Real Coach's Statement",
                    "Statement from the REAL Coach Williams:\n\n'I do NOT have any social media accounts with that name. I would NEVER ask students for personal information through social media. All official camp registrations go through the school office. Please report this fake account immediately.'",
                    "", "", true,
                    "The real coach confirmed this is fake")
            ),
            questions = listOf(
                Question("q1", "What type of attack is this?",
                    listOf(
                        "Phishing via email",
                        "Social engineering through impersonation",
                        "A computer virus",
                        "A DDoS attack"
                    ), 1, "This is social engineering through impersonation. The attacker created a fake identity to manipulate students into sharing personal information.", "Social Engineering", 10),
                Question("q2", "What is the biggest red flag in the fake profile?",
                    listOf(
                        "The profile has a basketball photo",
                        "The account was created only 3 days ago with very few friends",
                        "The profile mentions the school",
                        "The coach uses social media"
                    ), 1, "A brand new account with very few connections is a major red flag. Real people build their social media presence over time.", "Social Engineering", 10),
                Question("q3", "Why does the fake coach say 'Don't tell other students'?",
                    listOf(
                        "Because there are limited spots",
                        "Because it's a surprise party",
                        "To prevent the victim from verifying the information with others",
                        "Because it's an exclusive event"
                    ), 2, "Scammers use secrecy to prevent victims from checking with others who might recognize the scam. If you can't share it, that's suspicious!", "Social Engineering", 10),
                Question("q4", "What should students do when they receive such a request?",
                    listOf(
                        "Accept the request and send the information",
                        "Ignore it and forget about it",
                        "Don't accept, verify with the real person in school, report the fake account",
                        "Create a fake account to investigate on their own"
                    ), 2, "Always verify suspicious contacts through official channels. Talk to the real person at school, report the fake account, and tell a trusted adult.", "Social Engineering", 10)
            ),
            badge = "",
            orderIndex = 1
        ),

        Case(
            id = "case_003",
            title = "The WiFi Trap",
            description = "A malicious WiFi hotspot is stealing data at the school café. Find the threat!",
            story = "📡 INCOMING REPORT:\n\nStudents at the school café have been reporting strange issues after connecting to WiFi. Some noticed money disappearing from online accounts, others got locked out of their social media.\n\nThe café has official WiFi called 'SchoolCafe_WiFi', but someone spotted a second network called 'SchoolCafe_FREE_WiFi' that appeared recently. Despite having a weaker signal, many students connected to it because it had no password.\n\nYour mission: Investigate this suspicious network and discover what's happening to students' data.",
            difficulty = "Medium",
            category = "Network Security",
            xpReward = 80,
            coinReward = 20,
            clues = listOf(
                Clue("c1", "text", "WiFi Network Scan",
                    "📡 Available Networks:\n\n1. SchoolCafe_WiFi (Official)\n   • Signal: ████████░░ Strong\n   • Security: WPA2 🔒\n   • Password Required: Yes\n\n2. SchoolCafe_FREE_WiFi (Suspicious)\n   • Signal: ████░░░░░░ Weak\n   • Security: None ⚠️\n   • Password Required: No\n   • First seen: 2 days ago",
                    "", "", true,
                    "Compare the security settings of both networks"),
                Clue("c2", "text", "Victim Report",
                    "📋 Student Victim Reports:\n\n• Student A: 'I logged into Instagram on the free WiFi. Next day, someone posted weird stuff from my account.'\n• Student B: 'I checked my bank app on the free WiFi. \$50 disappeared the next morning.'\n• Student C: 'I entered my email password on the free WiFi. Now I can't access my email - password was changed.'\n\nCommon pattern: All affected students used the FREE WiFi network.",
                    "", "", true,
                    "All victims used the same suspicious network"),
                Clue("c3", "text", "Technical Analysis",
                    "🔍 Technical Findings:\n\nThe 'SchoolCafe_FREE_WiFi' network is being broadcast from a small device hidden under a table in the corner of the café.\n\nThe device is a portable WiFi router running special intercept software. It captures all unencrypted data passing through it, including:\n• Login credentials\n• Bank details\n• Messages\n• Browsing history\n\nThis is known as an 'Evil Twin' attack.",
                    "", "", true,
                    "This is an Evil Twin WiFi attack")
            ),
            questions = listOf(
                Question("q1", "What type of attack is the 'SchoolCafe_FREE_WiFi'?",
                    listOf(
                        "A phishing email",
                        "An Evil Twin WiFi attack (Man-in-the-Middle)",
                        "A virus infection",
                        "A brute force attack"
                    ), 1, "This is an Evil Twin attack, a type of Man-in-the-Middle (MITM) attack where a fake WiFi access point mimics a legitimate one to intercept data.", "Network Security", 15),
                Question("q2", "Why is having 'no password' on a WiFi network dangerous?",
                    listOf(
                        "It makes the internet slower",
                        "It attracts too many users",
                        "Data sent over open WiFi is unencrypted and can be intercepted",
                        "It's actually safer because it's easier to connect"
                    ), 2, "Open (passwordless) WiFi networks don't encrypt data in transit. This means anyone on the network can potentially see what you're doing online.", "Network Security", 15),
                Question("q3", "How can students protect themselves on public WiFi?",
                    listOf(
                        "Always use the free option since it's faster",
                        "Use a VPN and avoid accessing sensitive accounts on public WiFi",
                        "Only use WiFi at home and never in public",
                        "Turn off your phone's WiFi permanently"
                    ), 1, "Using a VPN encrypts your data even on insecure networks. Also avoid logging into banking or sensitive accounts on public WiFi.", "Network Security", 15),
                Question("q4", "What is the best immediate action if you suspect you connected to a fake WiFi?",
                    listOf(
                        "Keep using it but be careful",
                        "Disconnect immediately, change all passwords from a safe network, enable 2FA",
                        "Delete the WiFi from your phone and ignore it",
                        "Try to hack the fake network back"
                    ), 1, "Disconnect immediately, then change all passwords you used while connected from a trusted network. Enable 2FA on all accounts.", "Network Security", 15)
            ),
            badge = "",
            orderIndex = 2
        ),

        Case(
            id = "case_004",
            title = "The Ransomware Attack",
            description = "The school computer lab has been hit by ransomware! Find the source.",
            story = "💻 EMERGENCY REPORT:\n\nThis morning, the school's computer lab went into chaos. Every screen displays a red warning message:\n\n'YOUR FILES HAVE BEEN ENCRYPTED! 🔒\nPay 0.5 Bitcoin within 48 hours or lose all your files forever!\nDO NOT try to remove this software or your files will be permanently deleted.'\n\nAll student projects, grades, and documents are locked. The school is in panic mode.\n\nInvestigation reveals that yesterday, a lab computer technician opened an email attachment called 'Urgent_System_Update.exe' from an unknown sender.\n\nYour mission: Analyze how this ransomware attack happened and determine the best course of action.",
            difficulty = "Medium",
            category = "Malware",
            xpReward = 100,
            coinReward = 25,
            clues = listOf(
                Clue("c1", "email", "The Malicious Email",
                    "From: system.admin.update@techsupp0rt-now.com\nTo: lab.tech@school.edu\nSubject: CRITICAL: Mandatory System Update Required\n\nDear IT Staff,\n\nA critical security vulnerability has been detected in your systems. You MUST install the attached update immediately to prevent data loss.\n\nPlease run the attached file: Urgent_System_Update.exe\n\nFailure to install within 24 hours may result in system compromise.\n\nBest regards,\nTechnical Support Team",
                    "system.admin.update@techsupp0rt-now.com", "Yesterday 2:15 PM", true,
                    "Notice the suspicious email domain and the .exe attachment"),
                Clue("c2", "text", "Ransomware Screen",
                    "⚠️ LOCKED SCREEN MESSAGE:\n\n🔒 ALL YOUR FILES ARE ENCRYPTED 🔒\n\nYour important files (documents, photos, databases) have been encrypted using military-grade AES-256 encryption.\n\nTo decrypt your files, you must:\n1. Buy 0.5 Bitcoin (~\$25,000)\n2. Send to wallet: 1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa\n3. Email proof to: decrypt_help@darkweb.onion\n\n⏰ Time remaining: 47:32:15\n\nWARNING: Do NOT attempt to:\n- Restart your computer\n- Remove this software\n- Contact law enforcement\n\nYour files will be PERMANENTLY DESTROYED!",
                    "", "", true,
                    "The threats about not contacting law enforcement are meant to scare victims"),
                Clue("c3", "text", "IT Investigation Report",
                    "🔍 IT Team Findings:\n\n• The .exe file was the ransomware itself, disguised as an update\n• It spread to 15 computers through the shared network\n• Lab computers had no antivirus software installed\n• System backups existed but were 3 months old\n• No other staff received this email - it was targeted\n• The school's email filter didn't catch the attachment",
                    "", "", true,
                    "Multiple security failures allowed this attack to succeed")
            ),
            questions = listOf(
                Question("q1", "What was the initial attack vector (how did the ransomware get in)?",
                    listOf(
                        "Through a USB drive",
                        "Through a phishing email with a malicious attachment",
                        "Through the school's website",
                        "Through a student's phone"
                    ), 1, "The ransomware was delivered through a phishing email containing a malicious .exe file disguised as a system update.", "Malware", 15),
                Question("q2", "Should the school pay the ransom?",
                    listOf(
                        "Yes, it's the fastest way to get files back",
                        "Yes, but negotiate for a lower amount",
                        "No, paying doesn't guarantee file recovery and funds criminals",
                        "No, but only because the school can't afford it"
                    ), 2, "Never pay ransom! Payment doesn't guarantee decryption, encourages more attacks, and funds criminal organizations. Instead, report to authorities and restore from backups.", "Malware", 15),
                Question("q3", "What security measures could have prevented this attack?",
                    listOf(
                        "Using faster computers",
                        "Having more IT staff",
                        "Updated antivirus, email filtering, regular backups, and staff training",
                        "Disconnecting from the internet entirely"
                    ), 2, "A layered defense approach including updated antivirus, email filtering, regular backups, and cybersecurity training for staff would have prevented or mitigated this attack.", "Malware", 15),
                Question("q4", "What should the school do RIGHT NOW?",
                    listOf(
                        "Turn off all computers and wait",
                        "Try to hack the attackers back",
                        "Isolate infected systems, report to authorities, restore from backups",
                        "Pay the ransom immediately before the deadline"
                    ), 2, "The correct response: isolate infected computers from the network, report to law enforcement, engage cybersecurity experts, and restore from backups.", "Malware", 15)
            ),
            badge = "perfect_score",
            orderIndex = 3
        ),

        Case(
            id = "case_005",
            title = "The Data Privacy Leak",
            description = "A popular app is secretly collecting student data. Uncover the truth!",
            story = "📱 INCOMING REPORT:\n\nA new app called 'StudyBuddy Pro' went viral among students at school. It offers free homework help and cool social features. Over 200 students downloaded it in one week.\n\nBut then strange things started happening:\n• Students receiving targeted spam messages\n• Personal photos appearing on unknown websites\n• Location data being shared without consent\n\nA tech-savvy student noticed the app was requesting way too many permissions and sending data to unknown servers.\n\nYour mission: Investigate StudyBuddy Pro and uncover the extent of the data privacy violation.",
            difficulty = "Hard",
            category = "Privacy",
            xpReward = 120,
            coinReward = 30,
            clues = listOf(
                Clue("c1", "text", "App Permission Analysis",
                    "📱 StudyBuddy Pro - Permissions Requested:\n\n✅ Expected:\n• Internet Access (for homework help)\n• Storage (to save notes)\n\n⚠️ Suspicious:\n• Camera (Why?)\n• Microphone (Why for a study app?)\n• Contacts (Access ALL your contacts)\n• Location (24/7 tracking)\n• SMS (Read all messages)\n• Call logs (See who you call)\n• Calendar (See your schedule)\n\nThe app requires ALL permissions before it works!",
                    "", "", true,
                    "A study app shouldn't need camera, microphone, or SMS access"),
                Clue("c2", "text", "Network Traffic Analysis",
                    "🔍 Data being sent from the app:\n\n• User profiles → server in unknown country\n• Contact lists → advertising company\n• Location data (every 5 min) → data broker\n• Photos → cloud storage (no encryption)\n• Browsing history → marketing firm\n• Device info → analytics company\n\n📊 Total data collected per user/day: ~50MB\n\nThe privacy policy (which nobody read) states:\n'By using StudyBuddy Pro, you agree that we may collect, process, share, and sell any data generated through our platform.'",
                    "", "", true,
                    "The app is selling user data to multiple third parties"),
                Clue("c3", "text", "Student Impact Report",
                    "📋 Reports from affected students:\n\n• 47 students received spam messages they never signed up for\n• 23 students found their profile photos on third-party websites\n• 15 students had their contacts harvested and spammed\n• 8 students reported location data being publicly visible\n• The app developer is based overseas with no local office\n• The app is NOT available on official app stores (shared via link)",
                    "", "", true,
                    "The app wasn't even on official stores - major red flag")
            ),
            questions = listOf(
                Question("q1", "Why is the app asking for so many permissions?",
                    listOf(
                        "To provide better homework help",
                        "To improve the user experience",
                        "To collect and sell personal data for profit",
                        "Because all apps need these permissions"
                    ), 2, "Apps requesting permissions unrelated to their core function are often collecting data to sell to advertisers and data brokers.", "Privacy", 20),
                Question("q2", "What was the first mistake students made?",
                    listOf(
                        "Using the app for homework",
                        "Downloading an app from an unofficial source without checking permissions",
                        "Telling their friends about it",
                        "Using the app at school"
                    ), 1, "Installing apps from unofficial sources and granting excessive permissions without reviewing them is dangerous. Always use official app stores and review permissions carefully.", "Privacy", 20),
                Question("q3", "What should students do now to protect their data?",
                    listOf(
                        "Just uninstall the app and forget about it",
                        "Uninstall the app, change all passwords, review permissions on other apps, report it",
                        "Keep using the app but turn off some permissions",
                        "Wait for the app developer to fix the issue"
                    ), 1, "Uninstall immediately, change passwords for all accounts, review and revoke unnecessary permissions on all apps, and report the app to authorities.", "Privacy", 20),
                Question("q4", "How can you protect yourself from similar apps in the future?",
                    listOf(
                        "Don't use any apps at all",
                        "Only use apps recommended by friends",
                        "Download only from official stores, check reviews, read permissions, research the developer",
                        "Only use free apps"
                    ), 2, "Protect yourself by: using official app stores, reading reviews, checking which permissions are requested, researching the developer, and reading privacy policies.", "Privacy", 20)
            ),
            badge = "data_guard",
            orderIndex = 4
        )
    )
}
