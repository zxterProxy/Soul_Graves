import java.net.Proxy
import java.net.InetSocketAddress
import java.nio.file.Path
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

plugins { java }

group = "dev.zxter"
version = "1.0.0-bta8.0.1"

val downloads = mapOf(
    "client" to Pair("https://downloads.betterthanadventure.net/bta-client/release/v8.0.1/client.jar",
        "389f042bfd5c02f2bb282303a679a2371e6d6d8c80c6d7afec0a9f48c749b982"),
    "server" to Pair("https://downloads.betterthanadventure.net/bta-server/release/v8.0.1/server.jar",
        "8a148b80ee71f54c328a5a0b9d4859ed6ff5310d3317405a14e74357da940106"),
    "loader" to Pair("https://maven.thesignalumproject.net/infrastructure/net/fabricmc/fabric-loader/0.18.4-bta.11/fabric-loader-0.18.4-bta.11.jar",
        "d498d0279a4a72fbc95b56a9c9f8be4ffc5838d516423ec11f21899abe86e4f9"),
    "mixin" to Pair("https://maven.fabricmc.net/net/fabricmc/sponge-mixin/0.17.0+mixin.0.8.7/sponge-mixin-0.17.0+mixin.0.8.7.jar",
        "e7889fcd185e4199052dcbcf0fe2128581cbf8630aea7feb37429667b1ba49a9")
)

val apiDir = layout.buildDirectory.dir("bta-api")
val prepareApi by tasks.registering {
    inputs.property("artifacts", downloads.toString())
    outputs.files(downloads.keys.map { name -> apiDir.map { it.file("$name.jar") } })
    doLast {
        val dir = apiDir.get().asFile.toPath()
        Files.createDirectories(dir)
        fun digest(file: Path): String = Files.newInputStream(file).use { stream ->
            val hash = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(65536)
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                hash.update(buffer, 0, count)
            }
            hash.digest().joinToString("") { "%02x".format(it) }
        }
        for ((name, artifact) in downloads) {
            val (url, checksum) = artifact
            val target = dir.resolve("$name.jar")
            if (Files.exists(target) && digest(target) == checksum) continue
            val temp = Files.createTempFile(dir, name, ".tmp")
            try {
                val proxyUrl = System.getenv("HTTPS_PROXY") ?: System.getenv("https_proxy")
                val proxy = if (proxyUrl.isNullOrBlank()) Proxy.NO_PROXY else {
                    val uri = URI(proxyUrl)
                    Proxy(Proxy.Type.HTTP,
                        InetSocketAddress(uri.host, if (uri.port > 0) uri.port else 80))
                }
                val connection = URI(url).toURL().openConnection(proxy)
                connection.connectTimeout = 15000
                connection.readTimeout = 60000
                connection.getInputStream().use { Files.copy(it, temp, StandardCopyOption.REPLACE_EXISTING) }
                check(digest(temp) == checksum) { "Incorrect SHA-256 for $name" }
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING)
            } finally { Files.deleteIfExists(temp) }
        }
    }
}

dependencies {
    compileOnly(files(downloads.keys.map { name -> apiDir.map { it.file("$name.jar") } }))
}
tasks.compileJava {
    dependsOn(prepareApi)
    options.encoding = "UTF-8"
    options.release.set(17)
    options.compilerArgs.add("-proc:none")
}
