package com.example.testapplication.Coroutines

import kotlinx.coroutines.*

fun main() = runBlocking {

    // tight cpu loop delay is not getting cpu time thread starvation is there as it runs on the main  thread only
    // to solve this either we use yield() , delay() i.e suspension point or run the launch in Dispatchers.Default where some worker thread can be assigned from the threadpool
/*
    val job = launch {

        while (isActive) {
            println("Still running")
            yield()
        }
    }

    delay(100)
    job.cancel()
*/

    /*-------------------------------------------------------*/

/* the output is like this
    Working 0
    Working 1
    Working 2           -> no working 3 because there is suspension point delay, and before it resumes it checks coroutine is canceled or not
    Cancelling Coroutine
    Main Ends
*/

/*    val job = launch {

        repeat(1000) { i ->
            println("Working $i")

            delay(500)
        }
    }

    delay(1500)

    println("Canceling coroutine")

    job.cancel()

    println("Main ends")

 */

    runBlocking {

        repeat(3) { id ->

            launch {

                repeat(5) {

                    yield()

                    println("Coroutine $id")
                }
            }
        }
    }



}

//isActive - manually stop check  -> job.isCancelled == false
//ensure active - throws exception automatically it is strict
//yield() - 1)checks cancellation 2)let scheduler to run other coroutines  i.e I'll pause briefly. Others may run.