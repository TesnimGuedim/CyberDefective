package com.cyberdetective.app.data.model

data class GlossaryItem(
    val term: String = "",
    val definition: String = "",
    val category: String = "",
    val example: String = ""
) {
    companion object {
        val GLOSSARY = listOf(
            GlossaryItem("Phishing", "A type of social engineering attack where attackers send fraudulent messages designed to trick a person into revealing sensitive information or installing malware.", "Social Engineering", "A fake email pretending to be from your bank asking you to verify your account."),
            GlossaryItem("Malware", "Malicious software designed to damage, disrupt, or gain unauthorized access to a computer system.", "Threats", "Viruses, trojans, ransomware, and spyware are all types of malware."),
            GlossaryItem("Ransomware", "A type of malware that encrypts your files and demands payment to restore access.", "Threats", "WannaCry and Petya are famous ransomware attacks."),
            GlossaryItem("Social Engineering", "Psychological manipulation of people into performing actions or divulging confidential information.", "Attacks", "A caller pretending to be IT support asking for your password."),
            GlossaryItem("Two-Factor Authentication (2FA)", "An extra layer of security requiring not only a password but also a second form of verification.", "Defense", "Using a code from your phone app in addition to your password."),
            GlossaryItem("Firewall", "A network security system that monitors and controls incoming and outgoing network traffic.", "Defense", "Your computer's built-in firewall blocks unauthorized connections."),
            GlossaryItem("VPN", "Virtual Private Network - encrypts your internet connection and hides your IP address.", "Defense", "Using a VPN on public WiFi to protect your data."),
            GlossaryItem("DDoS Attack", "Distributed Denial of Service - flooding a server with traffic to make it unavailable.", "Attacks", "Thousands of computers sending requests to crash a website."),
            GlossaryItem("Encryption", "The process of encoding data so only authorized parties can access it.", "Defense", "HTTPS encrypts data between your browser and websites."),
            GlossaryItem("Data Breach", "A security incident where information is accessed without authorization.", "Threats", "When hackers steal millions of user accounts from a company."),
            GlossaryItem("Spear Phishing", "A targeted phishing attack directed at a specific individual or organization.", "Social Engineering", "An email specifically crafted for you using your personal information."),
            GlossaryItem("Brute Force Attack", "An attack that tries every possible password combination until the correct one is found.", "Attacks", "A program trying millions of password combinations to break into an account."),
            GlossaryItem("Zero-Day Exploit", "An attack that targets a previously unknown vulnerability in software.", "Threats", "Hackers exploiting a bug in software before the developer knows about it."),
            GlossaryItem("Keylogger", "Software that records every keystroke made on a computer.", "Threats", "A hidden program recording your passwords as you type them."),
            GlossaryItem("Man-in-the-Middle (MITM)", "An attack where the attacker intercepts communication between two parties.", "Attacks", "Someone intercepting your data on an unsecured WiFi network.")
        )
    }
}

data class Lesson(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "",
    val orderIndex: Int = 0
) {
    companion object {
        val LESSONS = listOf(
            Lesson("l1", "🎣 What is Phishing?",
                "Phishing is one of the most common cyber attacks. Attackers send emails, messages, or create fake websites that look legitimate to trick you into giving away personal information.\n\n" +
                "🔑 Key Signs of Phishing:\n" +
                "• Urgent language (\"Act now!\" or \"Your account will be deleted!\")\n" +
                "• Suspicious sender email addresses\n" +
                "• Generic greetings (\"Dear Customer\" instead of your name)\n" +
                "• Spelling and grammar mistakes\n" +
                "• Suspicious links (hover to check before clicking)\n" +
                "• Requests for personal information\n\n" +
                "🛡️ How to Protect Yourself:\n" +
                "• Never click suspicious links\n" +
                "• Verify sender identity\n" +
                "• Use 2FA on all accounts\n" +
                "• Report phishing attempts",
                "Phishing", 1),

            Lesson("l2", "🔒 Password Security",
                "Your password is your first line of defense. A strong password makes it much harder for attackers to break in.\n\n" +
                "🔑 Rules for Strong Passwords:\n" +
                "• Use at least 12 characters\n" +
                "• Mix uppercase, lowercase, numbers, and symbols\n" +
                "• Don't use personal info (birthdays, pet names)\n" +
                "• Use a unique password for each account\n" +
                "• Consider using a password manager\n\n" +
                "❌ Bad Passwords:\n" +
                "• password123\n" +
                "• MyName2024\n" +
                "• 123456789\n\n" +
                "✅ Good Passwords:\n" +
                "• T!g3r\$Jump#Over9Fences\n" +
                "• Use a passphrase: \"correct-horse-battery-staple\"",
                "Password Security", 2),

            Lesson("l3", "🌐 Safe Browsing",
                "The internet is full of amazing content, but also hidden dangers. Here's how to browse safely.\n\n" +
                "🔑 Safe Browsing Tips:\n" +
                "• Look for HTTPS (🔒) in the URL bar\n" +
                "• Don't download files from untrusted sources\n" +
                "• Be careful with pop-ups and ads\n" +
                "• Use an ad blocker\n" +
                "• Keep your browser updated\n" +
                "• Don't save passwords in your browser\n\n" +
                "⚠️ Red Flags:\n" +
                "• Websites asking for unnecessary permissions\n" +
                "• Too-good-to-be-true offers\n" +
                "• Redirects to unknown websites\n" +
                "• Certificate warnings",
                "Safe Browsing", 3),

            Lesson("l4", "📱 Social Media Safety",
                "Social media is fun, but oversharing can put you at risk.\n\n" +
                "🔑 Safety Tips:\n" +
                "• Set profiles to private\n" +
                "• Don't share your location in real-time\n" +
                "• Be cautious of friend requests from strangers\n" +
                "• Think before you post (it's forever!)\n" +
                "• Don't share personal info (school, address)\n" +
                "• Watch out for fake accounts and bots\n\n" +
                "🛡️ Privacy Settings:\n" +
                "• Review app permissions regularly\n" +
                "• Disable location sharing\n" +
                "• Use strong, unique passwords\n" +
                "• Enable 2FA on all social accounts",
                "Social Media", 4),

            Lesson("l5", "🔐 Data Privacy",
                "Your personal data is valuable. Companies and hackers both want it.\n\n" +
                "🔑 What is Personal Data?\n" +
                "• Name, email, phone number\n" +
                "• Location data\n" +
                "• Browsing history\n" +
                "• Photos and messages\n" +
                "• Financial information\n\n" +
                "🛡️ Protect Your Data:\n" +
                "• Read privacy policies (at least the summary)\n" +
                "• Limit what you share online\n" +
                "• Use encrypted messaging apps\n" +
                "• Regularly delete old accounts\n" +
                "• Use a VPN on public WiFi\n" +
                "• Be careful with free apps (you might be the product!)",
                "Privacy", 5)
        )
    }
}
