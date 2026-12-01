package com.example.myapplication.data.model

enum class LoadError { NETWORK, RATE_LIMIT, SERVER, UNKNOWN }

class LoadException(val error: LoadError, cause: Throwable) : Exception(cause)
