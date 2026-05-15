package com.example.testapplication.Coroutines

import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@OptIn(DelicateCoroutinesApi::class)
suspend fun main() {

    coroutineScope {

        GlobalScope.launch {

            delay(2.seconds)

            println("Background work")
        }
    }

    println("Coroutine scope completed")
}