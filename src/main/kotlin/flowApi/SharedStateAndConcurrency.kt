package com.example.testapplication.flowApi

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger
import kotlin.system.measureTimeMillis


// it should print 100*1000 = 100000, but it gives random values as counter is not atomic  as internally counter++ does like read,modify,write val temp = counter ,counter= temp+1

//so we use @volatile
//volatile doesn't make it thread-safe It guarantees: Visibility i.e. When one thread changes the variable: other threads immediately see the latest value. Without volatile, threads may cache old values.
//Volatile only guarantees: atomic reads ,atomic writes NOT the entire increment operation.therefore the result still be wrong
//volatile makes it slower volatile forces memory synchronization between threads. That adds overhead. So: still incorrect ,slightly slower - Worst of both worlds.


suspend fun massiveRun(action: suspend () -> Unit) {
    val n = 100  // number of coroutines to launch
    val k = 1000 // times an action is repeated by each coroutine
    val time = measureTimeMillis {
        coroutineScope { // scope for coroutines
            repeat(n) {
                launch {
                    repeat(k) { action() }
                }
            }
        }
    }
    println("Completed ${n * k} actions in $time ms")
}

/*

var counter = 0

fun main() = runBlocking {
    withContext(Dispatchers.Default) {
        massiveRun {
            counter++
        }
    }
    println("Counter = $counter")
}

*/

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//Thread-Safe Data Structures
//Using AtomicInteger - correct 100000 will come
//Atomic Meaning: impossible to interrupt midway
//incrementAndGet() - This entire operation: READ + INCREMENT + WRITE happens as one indivisible atomic action. No race condition possible.
//Fast - because Atomic operations use low-level CPU instructions. - No heavy locking needed.
//Limitation - Not ideal for complex business logic. Example: if (balance > amount) { balance -= amount } This is multiple operations. Atomics become difficult for large state.

/*

val counter = AtomicInteger()

fun main() = runBlocking {
    withContext(Dispatchers.Default) {
        massiveRun {
            counter.incrementAndGet()
        }
    }

    println("Counter = $counter")
}


*/

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//Thread Confinement - Instead of synchronizing access: Allow only ONE thread to access the state.
//Coroutines run on many threads: Default Dispatcher BUT every increment switches to: CounterContext
//Very slow  - Each increment does: Thread Switch 100000 times. Thread/context switching is expensive.

//(single thread)
val counterContext = newSingleThreadContext("CounterContext")
var counter = 0

fun main() = runBlocking {
    withContext(Dispatchers.Default) {
        massiveRun {
            withContext(counterContext) {
                counter++
            }
        }
    }

    println("Counter = $counter")
}

//advancement coarse-grained thread confinement
//Ui Frameworks works like this way - Ex. Android Main Ui thread , JavaFX Ui thread
//Entire execution already runs on single thread. No repeated switching.

/*


fun main() = runBlocking {
    // confine everything to a single-threaded context
    withContext(counterContext) {
        massiveRun {
            counter++
        }
    }
    println("Counter = $counter")
}

*/


////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//Mutual Exclusion - Only ONE coroutine can enter critical section at a time.
//Before entering critical section mutex.lock() and after completion mute.unlock() is called
//convenient helper - mutex.withLock()
//mutex.withLock { counter++ } ---------------------->  mutex.lock() try { counter++ } finally { mutex.unlock()  }


/*

val mutex = Mutex()
var counter = 0

fun main() = runBlocking {
    withContext(Dispatchers.Default) {
        massiveRun {
            mutex.withLock {
                counter++
            }
        }
    }

    println("Counter = $counter")
}

*/