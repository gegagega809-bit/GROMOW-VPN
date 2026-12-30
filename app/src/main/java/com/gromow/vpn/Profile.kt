package com.gromow.vpn

data class VpnProfile(
    val id: String,
    val name: String,
    val source: String,
    val protocol: String
)

object ProfileParser {
    private val supported = setOf("vless", "vmess", "trojan", "ss", "shadowsocks", "hysteria2", "hy2", "tuic", "wireguard")

    fun parse(raw: String): Result<VpnProfile> = runCatching {
        val value = raw.trim()
        require(value.isNotEmpty()) { "Вставь VPN-ссылку." }
        val scheme = value.substringBefore("://", "").lowercase()
        require(scheme in supported) {
            "Пока распознаются ссылки VLESS, VMess, Trojan, Shadowsocks, Hysteria2, TUIC и WireGuard."
        }
        val fragment = value.substringAfter('#', "").takeIf { it.isNotBlank() }
        val host = value.substringAfter("://").substringBefore('@').substringBefore('/')
        val display = fragment?.let { java.net.URLDecoder.decode(it, Charsets.UTF_8.name()) }
            ?: host.ifBlank { scheme.uppercase() }
        VpnProfile(
            id = java.util.UUID.randomUUID().toString(),
            name = display,
            source = value,
            protocol = scheme.uppercase()
        )
    }
}
