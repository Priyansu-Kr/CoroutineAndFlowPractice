package com.example.testapplication.Coroutines

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main() = runBlocking {

    val parent = launch {

        launch {
            try {
                delay(Long.MAX_VALUE)
            }
            catch (e: CancellationException) {
                println("Cancelled Called $e")
            }finally {
                println("Child 1 cancelled")
            }
        }

        launch {
            try {
                delay(Long.MAX_VALUE)
            } finally {
                println("Child 2 cancelled")
            }
        }
    }

    delay(1000)

    parent.cancelAndJoin()
}