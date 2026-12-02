package com.jurisgames.tasks.ui

import java.util.Locale

/**
 * The app's words in the device's language: English, or Spanish (Latin American, "vos") when the device is set to
 * Spanish. Each English text is its own key; anything not in [ES] stays English. Placeholders are `{name}`.
 * The choice is made once at start; `-Dkt.lang=es|en` overrides it (tests).
 */
object Lang {
    @Volatile var spanish: Boolean = pick()

    fun pick(): Boolean = (System.getProperty("kt.lang")?.takeIf { it.isNotEmpty() } ?: Locale.getDefault().language) == "es"

    /** For day and month names. */
    val locale: Locale get() = if (spanish) Locale.forLanguageTag("es-419") else Locale.ENGLISH
}

fun tr(en: String): String = if (Lang.spanish) ES[en] ?: en else en

fun tr(en: String, vararg args: Pair<String, Any?>): String {
    var s = tr(en)
    for ((k, v) in args) s = s.replace("{$k}", v.toString())
    return s
}

/**
 * What an error says to the person: the engine's own words only when they are a known, worded message (a key of
 * [ES]), else [fallback], which says what to do next. Raw engine text never reaches the screen (cold UX review U-T10).
 */
fun userError(e: Throwable?, fallback: String): String {
    // The engine's own text (the generated exception's `message` is "msg=…", which matched no key before).
    val m = ((e as? com.jurisgames.tasks.core.KtException.Failed)?.msg ?: e?.message)?.trim()
    // U-S10: an engine message is never shown as is (English showed the raw text).
    CORE_WORDS[m]?.let { return tr(it) }
    // U-C8 (Ciclo review, general): nothing else the engine says is shown; the fallback says what to do next.
    // Not kept for Diagnostics: its export promises no task content, and a raw error may quote some.
    return fallback
}

/** The engine's messages that reach people, in the app's own words (the keys are the engine's text). */
val CORE_WORDS: Map<String?, String> = mapOf(
    "someone already joined, so it stays shared" to "Someone already joined, so it stays shared.", // built: the engine's message (unshare_list), matched in userError
    "not a backup file" to "This isn't a Tasks backup file.",  // built: a Rust core message (crates/), translated by tr() at run time
    "wrong backup password" to "Wrong backup password.",
    "password too short" to "The password is too short.",  // built: a Rust core message (crates/), translated by tr() at run time
    "no link code found for these words: check them, or it may have expired" to "No link code has these words. Check them; a code also stops working after a while.",  // built: a Rust core message (crates/), translated by tr() at run time
    "This is a device link code, not an invite. Open ☰ › Enter a link code." to "This is a device link code, not an invite. Open ☰ › Enter a link code.",
    "This is an invite to a list, not a device link. Open ☰ › Join a shared list." to "This is an invite to a list, not a device link. Open ☰ › Join a shared list.",  // built: a Rust core message (crates/), translated by tr() at run time
    "This isn't a Tasks backup file." to "This isn't a Tasks backup file.",
)

/** Day and month names without the trailing dot some languages put on short forms ("vie." -> "vie"). */
fun shortName(s: String): String = s.replace(".", "")

/** The other device's account summary ("Ana's phone · 2 lists (Groceries, Chores)") is made in its language. */
fun trSummary(s: String): String = if (!Lang.spanish) s else s
    .replace("no lists yet", "todavía sin listas")
    .replace(Regex("""\b1 list \("""), "1 lista (")
    .replace(Regex("""\b(\d+) lists \("""), "$1 listas (")
    .replace("a device", "un dispositivo")

val ES: Map<String, String> = mapOf(
    "Save a backup file" to "Guardar un archivo de copia",
    "Backup saved" to "Copia guardada",
    "Couldn't save the backup" to "No se pudo guardar la copia",
    "Open Tasks to see it" to "Abrí Tasks para verlo",
    "Wrong backup password." to "La contraseña de la copia no es correcta.",
    "The password is too short." to "La contraseña es muy corta.",
    "No link code has these words. Check them; a code also stops working after a while." to "Ningún código de vínculo tiene esas palabras. Revisalas; un código también deja de funcionar después de un tiempo.",
    "Invite made. Waiting for someone to join." to "Invitación creada. Esperando que alguien se una.",
    "Show invite" to "Ver invitación",
    "Stop sharing" to "Dejar de compartir",
    "{name} is on this device only again. The invite no longer opens it." to "{name}: otra vez solo en este dispositivo. La invitación ya no la abre.",
    "Couldn't stop sharing" to "No se pudo dejar de compartir",
    "Someone already joined, so it stays shared." to "Alguien ya se unió, así que se sigue compartiendo.",
    "Delete {name} for everyone?" to "¿Borrar {name} para todos?",
    "It is shared: it goes from every device that joined it." to "Está compartida: se borra de todos los dispositivos que se unieron.",
    "It goes from {people}'s devices too." to "También se borra de los dispositivos de {people}.",
    "Delete for everyone" to "Borrar para todos",
    "Your name (so the others know who did what)" to "Tu nombre (para que los demás sepan quién hizo qué)",
    "Someone" to "Alguien",
    "This isn't a Tasks backup file." to "No es un archivo de copia de Tasks.",
    "Backup password" to "Contraseña de la copia",
    "Change backup password" to "Cambiar la contraseña de la copia",
    "Backups will need this password to open, also on a new phone. If you forget it, they can't be opened." to "Las copias van a pedir esta contraseña para abrirse, también en un teléfono nuevo. Si la olvidás, no se pueden abrir.",
    "Password" to "Contraseña",
    "Repeat it" to "Repetila",
    "At least {n} characters" to "Al menos {n} caracteres",
    "The passwords don't match" to "Las contraseñas no coinciden",
    "Remove password" to "Quitar la contraseña",
    "Your backup has a password" to "Tu copia tiene contraseña",
    "That password doesn't open this backup." to "Esa contraseña no abre esta copia.",
    "wrong backup password" to "Contraseña de la copia incorrecta",
    "password too short" to "La contraseña es muy corta",  // built: a Rust core message (crates/), translated by tr() at run time
    "Restore" to "Restaurar",
    "Change it" to "Cambiarla",
    "Set one" to "Poner una",
    // lists and tasks
    "Lists" to "Listas",
    "My tasks" to "Mis tareas",
    "New list" to "Nueva lista",
    "Upcoming" to "Próximas",
    "Search" to "Buscar",
    "Search all your lists" to "Buscar en todas tus listas",
    "Nothing matches “{q}”" to "Nada coincide con “{q}”",
    "Clear" to "Limpiar", // not "Borrar": that is Delete (U-T24)
    "Starred" to "Destacadas",
    "Star" to "Destacar",
    "Assign to" to "Asignar a",
    "Not assigned" to "Sin asignar",
    "Assigned to me" to "Asignadas a mí",
    "Nothing assigned to you" to "No tenés nada asignado",
    "My Day" to "Mi día",
    "Suggestions" to "Sugerencias",
    "Add to My Day" to "Agregar a Mi día",
    "Added to My Day" to "Agregada a Mi día",
    "Remove from My Day" to "Quitar de Mi día",
    "Nothing in your day yet" to "Todavía no hay nada en tu día",
    "See suggestions ({n})" to "Ver sugerencias ({n})",
    "No suggestions right now" to "No hay sugerencias por ahora",
    "Earlier" to "Antes",
    "Due soon" to "Para pronto",
    "Add a task to {list}" to "Agregar una tarea a {list}",
    "Menu" to "Menú",
    "More" to "Más",
    "Add a task" to "Agregar una tarea",
    "Add an item" to "Agregar un artículo",
    "Add" to "Agregar",
    "Add your first task below" to "Agregá tu primera tarea abajo",
    "Completed" to "Completadas",
    "Completed ({n})" to "Completadas ({n})",
    "Done" to "Listo",
    "Delete" to "Borrar",
    "Undo" to "Deshacer",
    "Close" to "Cerrar",
    "Cancel" to "Cancelar",
    "Save" to "Guardar",
    "Create" to "Crear",
    "Name" to "Nombre",
    "Next" to "Siguiente",
    "Set" to "Listo",
    "Remove" to "Quitar",
    "Has pictures" to "Tiene fotos",
    "“{title}” again {when}" to "“{title}” otra vez {when}",
    "Deleted “{title}”" to "Se borró “{title}”",
    "Deleted {name}" to "Se borró {name}",
    "Couldn't share. Check your connection and try again." to "No se pudo compartir. Revisá la conexión y probá de nuevo.",
    "Couldn't save. Try again." to "No se pudo guardar. Probá de nuevo.",
    "Couldn't undo. Try again." to "No se pudo deshacer. Probá de nuevo.",
    "Couldn't restore. Check that it is a Tasks backup file." to "No se pudo restaurar. Revisá que sea una copia de Tasks.",
    "Couldn't save" to "No se pudo guardar",
    "Rename" to "Cambiar nombre",
    "Rename list" to "Cambiar el nombre de la lista",
    "Color and icon" to "Color e ícono",
    "Make it a to-do list" to "Hacerla lista de tareas",
    "Make it a shopping list" to "Hacerla lista de compras",
    "Shopping list (ticked items can be added back with a tap)" to "Lista de compras (lo tildado vuelve con un toque)",
    "Sort by" to "Ordenar por",
    "My order" to "Mi orden",
    "Date" to "Fecha",
    "Starred recently" to "Destacadas hace poco",
    "Delete completed ({n})" to "Borrar completadas ({n})",
    "Deleted {n} completed" to "Se borraron {n} completadas", "Deleted 1 completed" to "Se borró 1 completada",
    "Not starred" to "Sin destacar",
    "Has a star" to "Destacada",
    "Notifications are off for Tasks, so this won't ring." to "Las notificaciones de Tasks están apagadas, así que esto no va a sonar.",
    "Turn on" to "Activar",
    "Not sent yet: your newest changes are only on this device." to "Sin enviar: tus últimos cambios solo están en este dispositivo.",
    "the others last synced {when}" to "los demás sincronizaron por última vez {when}",
    "the others haven't synced yet" to "los demás todavía no sincronizaron",
    "Sent" to "Enviado",
    "saves as \"{title}\"" to "se guarda como \"{title}\"",
    "Grey" to "Gris",
    "Red" to "Rojo",
    "Orange" to "Naranja",
    "Yellow" to "Amarillo",
    "Green" to "Verde",
    "Teal" to "Verde azulado",
    "Blue" to "Azul",
    "Purple" to "Violeta",
    "Pink" to "Rosa",
    "Got an invite code? Join a shared list" to "¿Te pasaron un código? Unite a una lista compartida",
    "Move to top" to "Mover arriba de todo",
    "Move to bottom" to "Mover abajo de todo",
    "Add what you want to get done today. Tomorrow starts empty." to "Agregá lo que querés hacer hoy. Mañana empieza vacío.",
    "Nothing starred. Tap ☆ on a task to see it here." to "Nada destacado. Tocá ☆ en una tarea para verla acá.",
    "Nothing here yet. Type below to add a task." to "Todavía no hay nada. Escribí abajo para agregar una tarea.",
    "Deleted {name} for everyone in it" to "Borraste {name} para todos los que la usan",
    "Delete list for everyone" to "Borrar la lista para todos",
    "Last hour" to "Última hora",
    "Last day" to "Último día",
    "Last 3 days" to "Últimos 3 días",
    "Last 30 days" to "Últimos 30 días",
    "Free and open source. No ads, no account." to "Gratis y de código abierto. Sin anuncios, sin cuenta.",
    "Source code" to "Código fuente",
    "Privacy" to "Privacidad",
    "Undo recent changes" to "Deshacer cambios recientes",
    "Undo recent changes…" to "Deshacer cambios recientes…",
    "{who} joined {list}, let in by {by}'s invite" to "{who} se unió a {list}, con la invitación de {by}",
    "{who} joined {list}" to "{who} se unió a {list}",
    "A new device" to "Un dispositivo nuevo",
    "OK" to "OK",
    "Light or dark" to "Claro u oscuro",
    "Share {name}" to "Compartir {name}",
    "People you invite can see and change this list. You get a link and a code to send them." to
        "Las personas que invites pueden ver y cambiar esta lista. Te damos un enlace y un código para mandarles.",
    "Create invite" to "Crear invitación",
    "Same as the system" to "Igual que el sistema",
    "Light" to "Claro",
    "Dark" to "Oscuro",
    "Advanced" to "Avanzado",
    "Lets this device pass along encrypted updates for other Tasks users. It can't read them. Uses some data and battery." to
        "Deja que este dispositivo pase actualizaciones cifradas de otras personas que usan Tasks. No las puede leer. Usa algo de datos y batería.",
    "When on, other Tasks users whose devices can't reach each other directly can connect through this computer. Everything stays encrypted." to
        "Si está activado, otras personas que usan Tasks y cuyos dispositivos no se alcanzan directamente pueden conectarse a través de esta computadora. Todo sigue cifrado.",
    "Export" to "Exportar",
    "Print list" to "Imprimir lista",
    "Print steps" to "Imprimir pasos",
    "Print notes" to "Imprimir notas",
    "Print" to "Imprimir",
    "Nothing to do" to "Nada pendiente",
    "(untitled)" to "(sin título)",
    "Undo changes…" to "Deshacer cambios…",
    "Delete list" to "Borrar lista",
    "Shared with " to "Compartida con ",
    "Invite" to "Invitar",
    "Invite someone" to "Invitar a alguien",
    "Share" to "Compartir",
    "Share…" to "Compartir…",
    "Overdue" to "Atrasadas",
    "Today" to "Hoy",
    "Tomorrow" to "Mañana",
    "Yesterday" to "Ayer",
    "Nothing with a date" to "Nada con fecha",
    "Move to today" to "Pasar a hoy",

    // details
    "Later today" to "Más tarde hoy",
    "Next week" to "La semana que viene",
    "Remind me" to "Recordarme",
    "No reminder" to "Sin recordatorio",
    "Pick…" to "Elegir…",
    "Repeat" to "Repetir",
    "Notes" to "Notas",
    "Add notes" to "Agregar notas",
    "The rest of this note ({kb} KB) is still on its way." to "El resto de esta nota ({kb} KB) todavía está en camino.",
    "Pictures" to "Fotos",
    "Picture" to "Foto",
    "Add picture" to "Agregar foto",
    "This picture is still on its way to this device." to "Esta foto todavía está llegando a este dispositivo.",
    "Steps" to "Pasos",
    "Add a step" to "Agregar un paso",
    "Move to list" to "Mover a la lista",
    "In 1 hour" to "En 1 hora",
    "Tomorrow 9:00" to "Mañana 9:00",
    "Remind {when}" to "Recordar: {when}",
    "Don't remind" to "No recordar",
    "Weekdays" to "Días de semana",
    "Every day" to "Todos los días",
    "Every week" to "Todas las semanas",
    "Every month" to "Todos los meses",
    "Every year" to "Todos los años",
    "Every {n} days" to "Cada {n} días",
    "Every {n} weeks" to "Cada {n} semanas",
    "Every {n} months" to "Cada {n} meses",
    "Every {n} years" to "Cada {n} años",

    // appearance and settings
    "{name} (you)" to "{name} (vos)",
    "More colors…" to "Más colores…",
    "Soft" to "Suave",
    "Normal" to "Normal",
    "Vivid" to "Intenso",
    "None" to "Ninguno",
    "Settings" to "Ajustes",
    "Sync in the background" to "Sincronizar en segundo plano",
    "Notify me when others change a list" to "Avisarme cuando otros cambian una lista",
    "Help others sync" to "Ayudar a otros a sincronizar",
    "On Wi-Fi while charging (and on Wi-Fi while open)" to "Con Wi-Fi mientras carga (y con Wi-Fi con la app abierta)",
    "On Wi-Fi while the app is open" to "Con Wi-Fi con la app abierta",
    "On" to "Siempre",
    "Off" to "Nunca",
    "Relay connections for others" to "Pasar conexiones de otros",
    "Start with computer" to "Abrir al iniciar la computadora",
    "Appearance" to "Apariencia",
    "Use wallpaper colors" to "Usar los colores del fondo de pantalla",
    "Default" to "Predeterminado",  // built: a Rust core message (crates/), translated by tr() at run time
    "Forest" to "Bosque",  // built: a Rust core message (crates/), translated by tr() at run time
    "Ocean" to "Océano",  // built: a Rust core message (crates/), translated by tr() at run time
    "Sunset" to "Atardecer",  // built: a Rust core message (crates/), translated by tr() at run time
    "Paper" to "Papel",  // built: a Rust core message (crates/), translated by tr() at run time
    "Thanks! Your message was sent." to "¡Gracias! Tu mensaje se envió.",
    "Version {v}" to "Versión {v}",
    "Diagnostics" to "Diagnóstico",
    "Export log" to "Exportar registro",
    "Copied" to "Copiado",

    // feedback
    "Send feedback" to "Enviar comentarios",
    "See what's sent" to "Ver qué se envía",
    "Hide what's sent" to "Ocultar qué se envía",
    "Something isn't working" to "Algo no funciona",
    "An idea" to "Una idea",
    "Something else" to "Otra cosa",
    "Too many reports from this network today. Please try again tomorrow, or write to hello@jurisgames.com." to
        "Demasiados mensajes desde esta red hoy. Probá de nuevo mañana o escribí a hello@jurisgames.com.",
    "That email doesn't look right." to "Ese email no parece correcto.",
    "The technical details are too big. Untick them and send again." to "Los detalles técnicos son demasiado grandes. Destildalos y enviá de nuevo.",
    "It couldn't be sent. Check your connection and try again, or write to hello@jurisgames.com." to
        "No se pudo enviar. Revisá la conexión y probá de nuevo, o escribí a hello@jurisgames.com.",
    "Write a few words first." to "Escribí algunas palabras primero.",
    "Sending…" to "Enviando…",
    "Send" to "Enviar",
    "It goes to the person who makes this app. Thanks for helping!" to "Le llega a quien hace esta app. ¡Gracias por ayudar!",
    "What happened, or what would make it better?" to "¿Qué pasó, o qué la haría mejor?",
    "Your email, if you'd like an answer (optional)" to "Tu email, si querés una respuesta (opcional)",
    "Include technical details" to "Incluir detalles técnicos",
    "Sync state, relays, storage sizes, app version and system. Never your lists, tasks or names." to
        "Estado de la sincronización, relays, tamaños guardados, versión de la app y sistema. Nunca tus listas, tareas ni nombres.",

    // sharing, joining, linking devices
    "Join a shared list" to "Unirme a una lista compartida",
    "Join" to "Unirme",
    "Enter the code" to "Escribí el código",
    "Paste" to "Pegar",
    "or scan a QR code" to "o escaneá un código QR",
    "This can take a minute, keep the app open" to "Puede tardar un minuto, dejá la app abierta",
    "Finding the list…" to "Buscando la lista…",
    "Not found yet. You can close this: the app keeps looking and tells you when you're in." to
        "Todavía no apareció. Podés cerrar esto: la app sigue buscando y te avisa cuando entres.",
    "You're in: {group}" to "Entraste: {group}",
    "Asked to join {group} (from {who}). You're let in as soon as they're online." to
        "Pediste entrar a {group} (de {who}). Entrás apenas esa persona esté conectada.",
    "That code didn't work. Check it with the person who sent it." to "Ese código no funcionó. Revisalo con quien te lo mandó.",
    "Invite to {name}" to "Invitar a {name}",
    "Anyone with this link or code can open this list and join, until it expires. Share it only with the people you invite." to
        "Cualquiera con este enlace o código puede abrir esta lista y unirse, hasta que venza. Compartilo solo con quienes invitás.",
    "Your name" to "Tu nombre",
    "Linking: this device joins your other one as soon as it's online" to "Vinculando: este dispositivo se une al otro apenas esté conectado",
    "Import a list file" to "Importar un archivo de lista",
    "Please update to keep using shared lists: {v}" to "Actualizá para seguir usando las listas compartidas: {v}",
    "Update" to "Actualizar",
    "A newer version is available to use certain features" to "Hay una versión nueva para usar algunas funciones",
    "Version {v} is available" to "Ya está la versión {v}",
    "New device linked: {name}" to "Nuevo dispositivo vinculado: {name}",
    "a device" to "un dispositivo",
    "Restored from a backup: {n} of your lists are back" to "Restaurado desde una copia: volvieron {n} de tus listas",
    "; shared lists open for editing once someone in them is online" to "; las compartidas se pueden editar cuando alguien de ellas esté conectado",
    "Your previous device can still see {n} shared list. Lost or stolen?" to "Tu dispositivo anterior todavía puede ver {n} lista compartida. ¿Se perdió o te lo robaron?",
    "Your previous device can still see {n} shared lists. Lost or stolen?" to "Tu dispositivo anterior todavía puede ver {n} listas compartidas. ¿Se perdió o te lo robaron?",
    "Remove it" to "Quitarlo",
    "Keep it" to "Dejarlo",
    "Link copied" to "Enlace copiado",
    "Copy link" to "Copiar enlace",
    "Or send them this code" to "O mandales este código",
    "Code copied" to "Código copiado",
    "Copy code" to "Copiar código",
    "Hide QR code" to "Ocultar código QR",
    "Show QR code" to "Mostrar código QR",
    "Works until {date}" to "Sirve hasta el {date}",
    "Looking…" to "Buscando…",
    "Linking gives that device everything: all the lists on this device, and a place in every list you share. Only go on if you made this code yourself on your other device." to
        "Vincular le da todo a ese dispositivo: todas las listas de este dispositivo y un lugar en cada lista que compartís. Seguí solo si hiciste este código vos en tu otro dispositivo.",
    "It calls itself “{name}” ({summary})" to "Se llama a sí mismo “{name}” ({summary})",
    "For safety, a device is linked only with the code shown on your other device: type it or scan it here." to
        "Por seguridad, un dispositivo se vincula solo con el código que muestra tu otro dispositivo: escribilo o escanealo acá.",
    ". The list on this device is added to them." to ". La lista de este dispositivo se suma a ellas.",
    ". The {n} lists on this device are added to them." to ". Las {n} listas de este dispositivo se suman a ellas.",
    "That code didn't work. Check it on your other device." to "Ese código no funcionó. Revisalo en tu otro dispositivo.",
    "Linking: this device joins as soon as your other one is online" to "Vinculando: este dispositivo se une apenas el otro esté conectado",
    "Couldn't link. Try again." to "No se pudo vincular. Probá de nuevo.",
    "Link" to "Vincular",
        "Code or link from your other device" to "Código o enlace de tu otro dispositivo",
    "Scan QR code" to "Escanear código QR",
    // messages from the core
    "no link code found for these words: check them, or it may have expired" to "No hay un código de vínculo con esas palabras: revisalas, o puede haber vencido",  // built: a Rust core message (crates/), translated by tr() at run time
    "This is an invite to a list, not a device link. Open ☰ › Join a shared list." to "Esto es una invitación, no un vínculo de dispositivo: usá ☰ › Unirme a una lista compartida",  // built: a Rust core message (crates/), translated by tr() at run time
    "This is a device link code, not an invite. Open ☰ › Enter a link code." to "Esto es un código para vincular un dispositivo, no una invitación. Abrí ☰ › Escribir un código para vincular.",

    // undo someone's changes
    "Undo someone's changes" to "Deshacer los cambios de alguien",
    "Whose changes?" to "¿Cambios de quién?",
    "Made in…" to "Hechos en…",
    "day" to "el último día",
    "Nothing to undo" to "No hay nada para deshacer",
    "Put back {n} change" to "Se deshizo {n} cambio",
    "Put back {n} changes" to "Se deshicieron {n} cambios",

    // phone and computer
    "Changes by others" to "Cambios de otros",
    "Joining" to "Uniéndote",
    "You're in {group}" to "Entraste en {group}",
    "Its lists are on this phone now." to "Sus listas ya están en este teléfono.",
    "Couldn't find that invite" to "No se encontró esa invitación",
    "Check the code with the person who sent it, or ask for a new one." to "Revisá el código con quien te lo mandó, o pedí uno nuevo.",
    "added" to "agregó",
    "completed" to "completó",
    "joined" to "se unió",
    " and " to " y ",
    "Couldn't read that image" to "No se pudo leer esa imagen",
    "Imported {name}" to "Se importó {name}",
    "Not a list file" to "No es un archivo de lista",
    "Share invite" to "Compartir invitación",
    "Export {name}" to "Exportar {name}",
    "Updates only while the app is open" to "Solo se actualiza con la app abierta",
    "This phone is stopping Tasks from syncing in the background, so shared lists and your other devices only update while the app is open. To fix it, allow background activity for Tasks in its battery settings." to
        "Este teléfono no deja que Tasks se sincronice en segundo plano, así que las listas compartidas y tus otros dispositivos solo se actualizan con la app abierta. Para arreglarlo, permití la actividad en segundo plano de Tasks en sus ajustes de batería.",
    "Battery settings" to "Ajustes de batería",
    "Not now" to "Ahora no",
    "Reminders on time" to "Recordatorios a horario",
    "Allow Tasks to set alarms so reminders ring exactly when you asked. Without it they still come, maybe a few minutes late." to
        "Permití que Tasks ponga alarmas para que los recordatorios suenen justo a la hora pedida. Sin eso igual llegan, quizás unos minutos tarde.",
    "Allow" to "Permitir",
    "Reminders" to "Recordatorios",
    "No lists yet" to "Todavía no hay listas",
    "Updated {time}" to "Actualizado {time}",
    "Open Tasks" to "Abrir Tasks",
    "Sync now" to "Sincronizar ahora",
    "Quit" to "Salir",
    "Add an image" to "Agregar una imagen",
    "Restore from a backup file" to "Restaurar desde un archivo de copia",
    "Show a link code" to "Mostrar un código para vincular",
    "Enter a link code" to "Escribir un código para vincular",
    "On your other device, open Tasks and tap Enter a link code (on its first screen or in its menu), then type this code or scan it." to "En tu otro dispositivo, abrí Tasks y tocá Escribir un código para vincular (en su primera pantalla o en su menú), y escribí este código o escanealo.",
    "Using Tasks on another device? Enter a link code" to "¿Usás Tasks en otro dispositivo? Escribí un código para vincular",
    "Your devices ({n})" to "Tus dispositivos ({n})",
    "Your devices" to "Tus dispositivos",
    "These devices have your lists and get every change." to "Estos dispositivos tienen tus listas y reciben cada cambio.",
    "{name} (this device)" to "{name} (este dispositivo)",
    "This device" to "Este dispositivo",
    "Another device" to "Otro dispositivo",
    "that device" to "ese dispositivo",
    "Remove {name}?" to "¿Quitar {name}?",
    "It stops getting new changes. What it already has stays on it until it is reset or Tasks is uninstalled there." to "Deja de recibir cambios nuevos. Lo que ya tiene queda ahí hasta que se restablezca o se desinstale Tasks en ese dispositivo.",
    "Removed {name}" to "Se quitó {name}",
    "Couldn't remove it. Try again." to "No se pudo quitar. Probá de nuevo.",
    "Nothing new in that backup: its tasks are already here" to "Nada nuevo en esa copia: sus tareas ya están acá",
    "Added 1 task from the backup" to "Se agregó 1 tarea desde la copia",
    "Added {n} tasks from the backup" to "Se agregaron {n} tareas desde la copia",
    "Added {n} tasks from the backup ({l} new lists)" to "Se agregaron {n} tareas desde la copia ({l} listas nuevas)",
    "Restore failed" to "No se pudo restaurar",
)
