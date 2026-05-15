package com.example.testapplication.Coroutines

import kotlinx.coroutines.*

fun main() = runBlocking {
// cancel and join example
/*
    val job = launch(Dispatchers.Default) {

        var count = 0

        while (isActive) {
            count++
        }

        println("Stopped at $count")
    }

    delay(1000)

    job.cancelAndJoin()
*/

// await cancellation example
/*    launch {

        println("Started")

        awaitCancellation()

        println("Never reached")
    }
*/

// withTimeout example

/*
    try {

        withTimeout(1000) {

            delay(5000)
        }

    } catch (e: TimeoutCancellationException) {

        println("Timed out")
    }

*/


// Non Cancellable

    withContext(NonCancellable) {
        delay(1000L)
        println("World!")
    }


    println("Finished")



}

//cancel ->only requests cancellation
//join -> wait for coroutine completion
//cancelAndJoin - > does both

//await cancellation -> Suspends FOREVER until coroutine canceled.
//with timeout -> automatically  cancel coroutine after duration  throws TimeoutCancellation Exception
//withTimeoutOrNull -> returns null instead of throwing exception
// Completable<Deferred> -> a value that will arrive later when you manually complete it
// await() -> it waits until completableDeffered.complete() is called
//Non Cancellable -> Temporarily disables cancellation for majorly cleanup
// run Interruptible -> To interrupt the thread when canceling a coroutine, use the runInterruptible() function
// prompt cancellable -> coroutine canceled BEFORE result delivered Then: Results gets discarded

/*

val serviceStarted = CompletableDeferred<Unit>()

fun startService() {
    println("Starting the service...")
    serviceStarted.complete(Unit)
}

suspend fun shutdownServiceAndWait() {
    println("Shutting down...")
    delay(100.milliseconds)
    println("Successfully shut down!")
}

suspend fun main() {
    withContext(Dispatchers.Default) {
        val childJob = launch {
            startService()
            try {
                awaitCancellation()
            } finally {
                withContext(NonCancellable) {
                    // Without withContext(NonCancellable),
                    // This function doesn't complete because the coroutine is canceled
                    shutdownServiceAndWait()
                }
            }
        }
        serviceStarted.await()
        childJob.cancel()
    }
    println("Exiting the program")
}

*/

//output
//Starting the service...
//Shutting down...
//Successfully shut down!
//Exiting the program