package dev.swiftide

object NativeBridge {
    init {
        runCatching { System.loadLibrary("swiftide_native") }
    }

    external fun version(): String
}
