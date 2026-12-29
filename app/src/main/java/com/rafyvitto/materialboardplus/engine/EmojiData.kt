package com.rafyvitto.materialboardplus.engine

/** Emoji panel categories and English / Spanish keywords for emoji suggestions. */
object EmojiData {

    data class Category(val key: String, val label: String, val emojis: List<String>)

    private fun split(s: String): List<String> = s.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

    val categories: List<Category> = listOf(
        Category(
            "smileys", "Smileys & emotion",
            split(
                """
                😀 😃 😄 😁 😆 😅 🤣 😂 🙂 🙃 🫠 😉 😊 😇 🥰 😍 🤩 😘 😗 ☺️ 😚 😙 🥲 😋 😛 😜 🤪 😝 🤑 🤗 🤭 🫢 🫣 🤫 🤔 🫡
                🤐 🤨 😐 😑 😶 🫥 😏 😒 🙄 😬 😮‍💨 🤥 🫨 😌 😔 😪 🤤 😴 😷 🤒 🤕 🤢 🤮 🤧 🥵 🥶 🥴 😵 😵‍💫 🤯 🤠 🥳 🥸 😎 🤓
                🧐 😕 🫤 😟 🙁 ☹️ 😮 😯 😲 😳 🥺 🥹 😦 😧 😨 😰 😥 😢 😭 😱 😖 😣 😞 😓 😩 😫 🥱 😤 😡 😠 🤬 😈 👿 💀 ☠️
                💩 🤡 👹 👺 👻 👽 👾 🤖 😺 😸 😹 😻 😼 😽 🙀 😿 😾 🙈 🙉 🙊 💌 💘 💝 💖 💗 💓 💞 💕 💟 ❣️ 💔 ❤️‍🔥 ❤️‍🩹 ❤️ 🩷
                🧡 💛 💚 💙 🩵 💜 🤎 🖤 🩶 🤍 💋 💯 💢 💥 💫 💦 💨 🕳️ 💬 👁️‍🗨️ 🗨️ 🗯️ 💭 💤
                """,
            ),
        ),
        Category(
            "people", "People & body",
            split(
                """
                👋 🤚 🖐️ ✋ 🖖 🫱 🫲 🫳 🫴 👌 🤌 🤏 ✌️ 🤞 🫰 🤟 🤘 🤙 👈 👉 👆 🖕 👇 ☝️ 🫵 👍 👎 ✊ 👊 🤛 🤜 👏 🙌 🫶 👐 🤲
                🤝 🙏 ✍️ 💅 🤳 💪 🦾 🦿 🦵 🦶 👂 🦻 👃 🧠 🫀 🫁 🦷 🦴 👀 👁️ 👅 👄 🫦 👶 🧒 👦 👧 🧑 👱 👨 🧔 👩 🧓 👴 👵 🙍
                🙎 🙅 🙆 💁 🙋 🧏 🙇 🤦 🤷 👮 🕵️ 💂 🥷 👷 🫅 🤴 👸 👳 👲 🧕 🤵 👰 🤰 🫃 🤱 👼 🎅 🤶 🦸 🦹 🧙 🧚 🧛 🧜 🧝 🧞 🧟
                💆 💇 🚶 🧍 🧎 🏃 💃 🕺 👯 🧖 🧗 🤺 🏇 ⛷️ 🏂 🏌️ 🏄 🚣 🏊 ⛹️ 🏋️ 🚴 🚵 🤸 🤼 🤽 🤾 🤹 🧘 🛀 🛌 👭 👫 👬 💏 💑 👪
                """,
            ),
        ),
        Category(
            "nature", "Animals & nature",
            split(
                """
                🐶 🐱 🐭 🐹 🐰 🦊 🐻 🐼 🐻‍❄️ 🐨 🐯 🦁 🐮 🐷 🐽 🐸 🐵 🐔 🐧 🐦 🐤 🐣 🐥 🦆 🦅 🦉 🦇 🐺 🐗 🐴 🦄 🐝 🪱 🐛 🦋 🐌
                🐞 🐜 🪰 🪲 🪳 🦟 🦗 🕷️ 🦂 🐢 🐍 🦎 🦖 🦕 🐙 🦑 🦐 🦞 🦀 🪼 🐡 🐠 🐟 🐬 🐳 🐋 🦈 🦭 🐊 🐅 🐆 🦓 🦍 🦧 🦣 🐘 🦛
                🦏 🐪 🐫 🦒 🦘 🦬 🐃 🐂 🐄 🐎 🐖 🐏 🐑 🦙 🐐 🦌 🐕 🐩 🦮 🐈 🐈‍⬛ 🪶 🐓 🦃 🦤 🦚 🦜 🦢 🦩 🕊️ 🐇 🦝 🦨 🦡 🦫 🦦 🦥
                🐁 🐀 🐿️ 🦔 🐾 🐉 🐲 🌵 🎄 🌲 🌳 🌴 🪵 🌱 🌿 ☘️ 🍀 🎍 🪴 🎋 🍃 🍂 🍁 🪺 🪹 🍄 🐚 🪸 🪨 🌾 💐 🌷 🌹 🥀 🪷 🌺 🌸
                🌼 🌻 🌞 🌝 🌛 🌜 🌚 🌕 🌖 🌗 🌘 🌑 🌒 🌓 🌔 🌙 🌎 🌍 🌏 🪐 💫 ⭐ 🌟 ✨ ⚡ ☄️ 💥 🔥 🌪️ 🌈 ☀️ 🌤️ ⛅ 🌥️ ☁️ 🌦️
                🌧️ ⛈️ 🌩️ 🌨️ ❄️ ☃️ ⛄ 🌬️ 💨 💧 💦 🫧 ☔ ☂️ 🌊 🌫️
                """,
            ),
        ),
        Category(
            "food", "Food & drink",
            split(
                """
                🍏 🍎 🍐 🍊 🍋 🍌 🍉 🍇 🍓 🫐 🍈 🍒 🍑 🥭 🍍 🥥 🥝 🍅 🍆 🥑 🫛 🥦 🥬 🥒 🌶️ 🫑 🌽 🥕 🫒 🧄 🧅 🥔 🍠 🫚 🥐 🥯
                🍞 🥖 🥨 🧀 🥚 🍳 🧈 🥞 🧇 🥓 🥩 🍗 🍖 🦴 🌭 🍔 🍟 🍕 🫓 🥪 🥙 🧆 🌮 🌯 🫔 🥗 🥘 🫕 🥫 🍝 🍜 🍲 🍛 🍣 🍱 🥟
                🦪 🍤 🍙 🍚 🍘 🍥 🥠 🥮 🍢 🍡 🍧 🍨 🍦 🥧 🧁 🍰 🎂 🍮 🍭 🍬 🍫 🍿 🍩 🍪 🌰 🥜 🫘 🍯 🥛 🍼 🫖 ☕ 🍵 🧃 🥤 🧋 🍶
                🍺 🍻 🥂 🍷 🫗 🥃 🍸 🍹 🧉 🍾 🧊 🥄 🍴 🍽️ 🥣 🥡 🥢 🧂
                """,
            ),
        ),
        Category(
            "activities", "Activities",
            split(
                """
                ⚽ 🏀 🏈 ⚾ 🥎 🎾 🏐 🏉 🥏 🎱 🪀 🏓 🏸 🏒 🏑 🥍 🏏 🪃 🥅 ⛳ 🪁 🏹 🎣 🤿 🥊 🥋 🎽 🛹 🛼 🛷 ⛸️ 🥌 🎿 🏆 🥇 🥈
                🥉 🏅 🎖️ 🏵️ 🎗️ 🎫 🎟️ 🎪 🤹 🎭 🩰 🎨 🎬 🎤 🎧 🎼 🎹 🥁 🪘 🎷 🎺 🪗 🎸 🪕 🎻 🪈 🎲 ♟️ 🎯 🎳 🎮 🎰 🧩 🎉 🎊 🎈
                🎁 🎀 🎃 🎆 🎇 🧨 🪅 🪩
                """,
            ),
        ),
        Category(
            "travel", "Travel & places",
            split(
                """
                🚗 🚕 🚙 🚌 🚎 🏎️ 🚓 🚑 🚒 🚐 🛻 🚚 🚛 🚜 🦯 🦽 🦼 🛴 🚲 🛵 🏍️ 🛺 🚨 🚔 🚍 🚘 🚖 🚡 🚠 🚟 🚃 🚋 🚞 🚝 🚄 🚅
                🚈 🚂 🚆 🚇 🚊 🚉 ✈️ 🛫 🛬 🛩️ 💺 🛰️ 🚀 🛸 🚁 🛶 ⛵ 🚤 🛥️ 🛳️ ⛴️ 🚢 ⚓ 🪝 ⛽ 🚧 🚦 🚥 🚏 🗺️ 🗿 🗽 🗼 🏰 🏯 🏟️
                🎡 🎢 🎠 ⛲ ⛱️ 🏖️ 🏝️ 🏜️ 🌋 ⛰️ 🏔️ 🗻 🏕️ ⛺ 🛖 🏠 🏡 🏘️ 🏚️ 🏗️ 🏭 🏢 🏬 🏣 🏤 🏥 🏦 🏨 🏪 🏫 🏩 💒 🏛️ ⛪ 🕌 🕍
                🛕 🕋 ⛩️ 🗾 🎑 🏞️ 🌅 🌄 🌠 🎇 🎆 🌇 🌆 🏙️ 🌃 🌌 🌉 🌁
                """,
            ),
        ),
        Category(
            "objects", "Objects",
            split(
                """
                ⌚ 📱 📲 💻 ⌨️ 🖥️ 🖨️ 🖱️ 🖲️ 🕹️ 🗜️ 💽 💾 💿 📀 📼 📷 📸 📹 🎥 📽️ 🎞️ 📞 ☎️ 📟 📠 📺 📻 🎙️ 🎚️ 🎛️ 🧭 ⏱️ ⏲️ ⏰ 🕰️
                ⌛ ⏳ 📡 🔋 🪫 🔌 💡 🔦 🕯️ 🪔 🧯 🛢️ 💸 💵 💴 💶 💷 🪙 💰 💳 💎 ⚖️ 🪜 🧰 🪛 🔧 🔨 ⚒️ 🛠️ ⛏️ 🪚 🔩 ⚙️ 🪤 🧱 ⛓️
                🧲 🔫 💣 🧨 🪓 🔪 🗡️ ⚔️ 🛡️ 🚬 ⚰️ 🪦 ⚱️ 🏺 🔮 📿 🧿 🪬 💈 ⚗️ 🔭 🔬 🕳️ 🩹 🩺 🩻 🩼 💊 💉 🩸 🧬 🦠 🧫 🧪 🌡️ 🧹
                🪠 🧺 🧻 🚽 🚰 🚿 🛁 🛀 🧼 🪥 🪒 🧽 🪣 🧴 🛎️ 🔑 🗝️ 🚪 🪑 🛋️ 🛏️ 🛌 🧸 🪆 🖼️ 🪞 🪟 🛍️ 🛒 🎁 🎈 🎏 🎀 🪄 🪅 🎊 🎉
                🎎 🏮 🎐 🧧 ✉️ 📩 📨 📧 💌 📥 📤 📦 🏷️ 🪧 📪 📫 📬 📭 📮 📯 📜 📃 📄 📑 🧾 📊 📈 📉 🗒️ 🗓️ 📆 📅 🗑️ 📇 🗃️ 🗳️
                🗄️ 📋 📁 📂 🗂️ 🗞️ 📰 📓 📔 📒 📕 📗 📘 📙 📚 📖 🔖 🧷 🔗 📎 🖇️ 📐 📏 🧮 📌 📍 ✂️ 🖊️ 🖋️ ✒️ 🖌️ 🖍️ 📝 ✏️ 🔍 🔎
                🔏 🔐 🔒 🔓
                """,
            ),
        ),
        Category(
            "symbols", "Symbols",
            split(
                """
                ❤️ 🧡 💛 💚 💙 💜 🖤 🤍 🤎 💔 ❣️ 💕 💞 💓 💗 💖 💘 💝 💟 ☮️ ✝️ ☪️ 🕉️ ☸️ ✡️ 🔯 🕎 ☯️ ☦️ 🛐 ⛎ ♈ ♉ ♊ ♋ ♌
                ♍ ♎ ♏ ♐ ♑ ♒ ♓ 🆔 ⚛️ 🉑 ☢️ ☣️ 📴 📳 🈶 🈚 🈸 🈺 🈷️ ✴️ 🆚 💮 🉐 ㊙️ ㊗️ 🈴 🈵 🈹 🈲 🅰️ 🅱️ 🆎 🆑 🅾️ 🆘 ❌ ⭕
                🛑 ⛔ 📛 🚫 💯 💢 ♨️ 🚷 🚯 🚳 🚱 🔞 📵 🚭 ❗ ❕ ❓ ❔ ‼️ ⁉️ 🔅 🔆 〽️ ⚠️ 🚸 🔱 ⚜️ 🔰 ♻️ ✅ 🈯 💹 ❇️ ✳️ ❎ 🌐
                💠 Ⓜ️ 🌀 💤 🏧 🚾 ♿ 🅿️ 🛗 🈳 🈂️ 🛂 🛃 🛄 🛅 🚹 🚺 🚼 ⚧️ 🚻 🚮 🎦 📶 🈁 🔣 ℹ️ 🔤 🔡 🔠 🆖 🆗 🆙 🆒 🆕 🆓 0️⃣
                1️⃣ 2️⃣ 3️⃣ 4️⃣ 5️⃣ 6️⃣ 7️⃣ 8️⃣ 9️⃣ 🔟 🔢 #️⃣ *️⃣ ⏏️ ▶️ ⏸️ ⏯️ ⏹️ ⏺️ ⏭️ ⏮️ ⏩ ⏪ ⏫ ⏬ ◀️ 🔼 🔽 ➡️ ⬅️ ⬆️ ⬇️ ↗️ ↘️ ↙️
                ↖️ ↕️ ↔️ ↪️ ↩️ ⤴️ ⤵️ 🔀 🔁 🔂 🔄 🔃 🎵 🎶 ➕ ➖ ➗ ✖️ 🟰 ♾️ 💲 💱 ™️ ©️ ®️ 〰️ ➰ ➿ 🔚 🔙 🔛 🔝 🔜 ✔️ ☑️ 🔘
                🔴 🟠 🟡 🟢 🔵 🟣 ⚫ ⚪ 🟤 🔺 🔻 🔸 🔹 🔶 🔷 🔳 🔲 ▪️ ▫️ ◾ ◽ ◼️ ◻️ 🟥 🟧 🟨 🟩 🟦 🟪 ⬛ ⬜ 🟫 🔈 🔇 🔉 🔊 🔔 🔕
                📣 📢 💬 💭 🗯️ ♠️ ♣️ ♥️ ♦️ 🃏 🎴 🀄 🕐 🕑 🕒 🕓 🕔 🕕 🕖 🕗 🕘 🕙 🕚 🕛
                """,
            ),
        ),
        Category(
            "flags", "Flags",
            split(
                """
                🏳️ 🏴 🏁 🚩 🏳️‍🌈 🏳️‍⚧️ 🏴‍☠️ 🇺🇸 🇪🇸 🇲🇽 🇦🇷 🇨🇴 🇨🇱 🇵🇪 🇻🇪 🇪🇨 🇬🇹 🇨🇺 🇧🇴 🇩🇴 🇭🇳 🇵🇾 🇸🇻 🇳🇮 🇨🇷 🇵🇦 🇺🇾 🇵🇷 🇬🇶
                🇬🇧 🇨🇦 🇦🇺 🇳🇿 🇮🇪 🇧🇷 🇵🇹 🇫🇷 🇩🇪 🇮🇹 🇳🇱 🇧🇪 🇨🇭 🇦🇹 🇸🇪 🇳🇴 🇩🇰 🇫🇮 🇮🇸 🇵🇱 🇺🇦 🇬🇷 🇹🇷 🇷🇺 🇮🇱 🇪🇬 🇿🇦 🇳🇬
                🇰🇪 🇲🇦 🇮🇳 🇵🇰 🇨🇳 🇯🇵 🇰🇷 🇹🇼 🇭🇰 🇸🇬 🇹🇭 🇻🇳 🇵🇭 🇮🇩 🇲🇾 🇸🇦 🇦🇪 🇶🇦 🇪🇺 🇺🇳
                """,
            ),
        ),
    )

    /** keyword (folded) -> emojis. English and Spanish. */
    private val keywords: Map<String, List<String>> = buildMap {
        fun k(emojis: String, vararg words: String) {
            val list = split(emojis)
            for (w in words) put(TextFolding.fold(w), (get(TextFolding.fold(w)).orEmpty() + list).distinct())
        }
        k("❤️ 😍 🥰", "love", "amor", "te amo", "quiero", "loving", "amo")
        k("😂 🤣", "lol", "haha", "jaja", "jajaja", "hahaha", "funny", "gracioso", "risa", "lmao")
        k("😊 🙂", "happy", "feliz", "contento", "contenta", "smile", "sonrisa", "glad")
        k("😢 😭", "sad", "triste", "cry", "llorar", "crying", "llorando")
        k("😡 😠", "angry", "enojado", "enojada", "mad", "furioso", "molesto")
        k("👍", "ok", "okay", "vale", "bien", "good", "great", "genial", "perfect", "perfecto", "yes", "si", "sí")
        k("👎", "bad", "mal", "malo", "no")
        k("🙏", "please", "thanks", "thank", "gracias", "porfa", "favor", "pray", "dios")
        k("🎉 🥳", "party", "fiesta", "congrats", "congratulations", "felicidades", "felicitaciones", "celebrate", "celebrar")
        k("🎂 🎁", "birthday", "cumpleaños", "cumple", "regalo", "gift")
        k("🔥", "fire", "fuego", "hot", "lit", "caliente")
        k("😴 💤", "sleep", "sleepy", "dormir", "sueño", "tired", "cansado", "cansada", "night", "noche")
        k("☀️ 🌞", "sun", "sol", "sunny", "morning", "mañana", "día", "day")
        k("🌧️ ☔", "rain", "lluvia", "llueve", "raining")
        k("☕", "coffee", "café", "cafe")
        k("🍕", "pizza")
        k("🍔", "burger", "hamburguesa", "hamburger")
        k("🍺 🍻", "beer", "cerveza", "cheers", "salud")
        k("🍷", "wine", "vino")
        k("🌮", "taco", "tacos")
        k("🐶", "dog", "perro", "perrito", "puppy")
        k("🐱", "cat", "gato", "gatito", "kitten")
        k("🏠 🏡", "home", "house", "casa", "hogar")
        k("💼", "work", "trabajo", "job", "office", "oficina")
        k("📚", "school", "escuela", "study", "estudiar", "book", "libro", "books", "libros")
        k("💪", "strong", "fuerte", "gym", "workout", "ejercicio")
        k("⚽", "soccer", "football", "fútbol", "futbol", "gol", "goal")
        k("🎵 🎶", "music", "música", "musica", "song", "canción", "cancion")
        k("✈️", "travel", "viaje", "viajar", "flight", "vuelo", "plane", "avión")
        k("🚗", "car", "carro", "coche", "auto", "drive", "manejar")
        k("💯", "100", "exactly", "exacto", "totally", "totalmente")
        k("🤔", "think", "pensar", "hmm", "maybe", "quizás", "quizas", "tal")
        k("😎", "cool", "chido", "chévere", "chevere", "guay")
        k("😱", "omg", "wow", "dios mío", "shock", "scared", "miedo")
        k("👋", "hi", "hello", "hola", "hey", "bye", "adiós", "adios", "chao", "chau")
        k("😘", "kiss", "beso", "besos", "xoxo", "muah")
        k("🤗", "hug", "abrazo", "abrazos")
        k("💔", "heartbroken", "breakup", "corazón roto")
        k("❤️", "heart", "corazón", "corazon")
        k("🌹", "rose", "rosa", "flower", "flor")
        k("🎄 🎅", "christmas", "navidad", "xmas", "santa")
        k("🎃 👻", "halloween")
        k("💰 💵", "money", "dinero", "plata", "cash", "pay", "pagar")
        k("📱", "phone", "teléfono", "telefono", "celular", "call", "llamar", "llamada")
        k("⏰", "time", "tiempo", "hora", "late", "tarde", "alarm", "alarma")
        k("✅", "done", "listo", "lista", "check", "hecho")
        k("❌", "cancel", "cancelar", "wrong", "error", "incorrecto")
        k("🙈", "oops", "ups", "embarrassed", "vergüenza")
        k("🥺", "please", "pls", "plis", "cute", "lindo", "linda")
        k("😋", "yummy", "delicious", "delicioso", "rico", "rica", "food", "comida")
        k("🤒", "sick", "enfermo", "enferma", "ill")
        k("🍿", "movie", "película", "pelicula", "cine", "film")
        k("🏖️", "beach", "playa", "vacation", "vacaciones", "holiday")
    }

    /** Up to [limit] emojis matching a typed word. */
    fun suggestionsFor(word: String, limit: Int = 2): List<String> =
        keywords[TextFolding.fold(word.trim())]?.take(limit).orEmpty()
}
