package design.codeux.autofill_service

/** A settings result belongs to one activity, including its configuration changes. */
internal class ProviderSetup {
    private var reply: ((Boolean) -> Unit)? = null

    fun start(result: (Boolean) -> Unit): Boolean {
        if (reply != null) return false
        reply = result
        return true
    }

    fun finish(enabled: Boolean) {
        take()?.invoke(enabled)
    }

    fun take(): ((Boolean) -> Unit)? {
        val pending = reply
        reply = null
        return pending
    }

    fun detach(changingConfiguration: Boolean) {
        if (!changingConfiguration) finish(false)
    }
}
