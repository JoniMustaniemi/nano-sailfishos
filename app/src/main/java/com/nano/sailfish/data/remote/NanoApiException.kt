package com.nano.sailfish.data.remote

sealed class NanoApiException(message: String) : Exception(message) {
    class Unauthorized(message: String = "Invalid API key.") : NanoApiException(message)

    class HttpError(val statusCode: Int, message: String) : NanoApiException(message)

    class Network(message: String = "Could not reach Nano. Check the URL and network.") : NanoApiException(message)

    class NotConfigured(message: String) : NanoApiException(message)
}