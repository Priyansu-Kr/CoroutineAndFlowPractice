package com.example.testapplication.Coroutines

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.produce

fun main() = runBlocking<Unit> {
    val channel = Channel<Int>()
    launch {
        for (i in 1..5) {
            println("Sending $i")
            channel.send(i)
        }
    }

    launch {
        repeat(5) {
            val value = channel.receive()
            println("Received $value")
        }
    }
}

fun log(message: Any?) {
    println("[${Thread.currentThread().name}] $message")
}


/*
Instead of manually creating channel + launch,
Kotlin gives: produce { }  - produce: - launches a coroutine + creates a channel + returns ReceiveChannel


fun CoroutineScope.produceSquares() = produce<Int> {

    for (x in 1..5) {
        send(x * x)
    }
}

fun main() = runBlocking {

    val squares = produceSquares()

    for (x in squares) {
        println(x)
    }
}

*/


//Another Example  - Sieve of Eratosthenes
//numbersFrom -> filter(2) -> filter(3) -> filter(5) -> ...
/*

fun main() = runBlocking {
    var cur = numbersFrom(2)
    repeat(10) {
        val prime = cur.receive()
        println(prime)
        cur = filter(cur, prime)
    }
    coroutineContext.cancelChildren() // cancel all children to let main finish
}

fun CoroutineScope.numbersFrom(start: Int) = produce<Int> {
    var x = start
    while (true) send(x++) // infinite stream of integers from start
}

fun CoroutineScope.filter(numbers: ReceiveChannel<Int>, prime: Int) = produce<Int> {
    for (x in numbers) if (x % prime != 0) send(x)
}

*/

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//fanOut - One producer coroutine sends data to a channel, and multiple consumer coroutines receive from the same channel.
// there is no fixed order and no fix distribution among the processors

/*

fun main() = runBlocking<Unit> {
    val producer = produceNumbers()
    repeat(5) { launchProcessor(it, producer) }
    delay(950)
    producer.cancel() // cancel producer coroutine and thus kill them all
}

fun CoroutineScope.produceNumbers() = produce<Int> {
    var x = 1 // start from 1
    while (true) {
        send(x++) // produce next
        delay(100) // wait 0.1s
    }
}

fun CoroutineScope.launchProcessor(id: Int, channel: ReceiveChannel<Int>) = launch {
    for (msg in channel) {
        println("Processor #$id received $msg")
    }
}

*/

// output
//Processor #0 received 1
//Processor #0 received 2
//Processor #1 received 3
//Processor #2 received 4
//Processor #3 received 5
//Processor #4 received 6
//Processor #0 received 7
//Processor #1 received 8
//Processor #2 received 9
//Processor #3 received 10

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

// fanIn - Multiple coroutines may send to the same channel. For example, let us have a channel of strings, and a suspending function that repeatedly sends a specified string to this channel with a specified delay

/*

fun main() = runBlocking {
    val channel = Channel<String>()
    launch { sendString(channel, "foo", 200L) }
    launch { sendString(channel, "BAR!", 500L) }
    repeat(6) { // receive first six
        println(channel.receive())
    }
    coroutineContext.cancelChildren() // cancel all children to let main finish
}

suspend fun sendString(channel: SendChannel<String>, s: String, time: Long) {
    while (true) {
        delay(time)
        channel.send(s)
    }
}

*/

//output
//foo
//foo
//BAR!
//foo
//foo
//BAR!


////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//Buffered Channels
//The channels shown so far had no buffer. Unbuffered channels transfer elements when sender and receiver meet each other (aka rendezvous). If send is invoked first, then it is suspended until receive is invoked, if receive is invoked first, it is suspended until send is invoked.
//The first four elements are added to the buffer and the sender suspends when trying to send the fifth one.

/*

fun main() = runBlocking<Unit> {
    val channel = Channel<Int>(4) // create buffered channel
    val sender = launch { // launch sender coroutine
        repeat(10) {
            println("Sending $it") // print before sending each element
            channel.send(it) // will suspend when buffer is full
        }
    }
    // don't receive anything... just wait....
    delay(1000)
    sender.cancel() // cancel sender coroutine
}

*/
//output
//Sending 0
//Sending 1
//Sending 2
//Sending 3
//Sending 4

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
//Fairness in channel
//Send and receive operations to channels are fair with respect to the order of their invocation from multiple coroutines. They are served in first-in first-out order, e.g. the first coroutine to invoke receive gets the element.

/*

data class Ball(var hits: Int)

fun main() = runBlocking {
    val table = Channel<Ball>() // a shared table
    launch { player("ping", table) }
    launch { player("pong", table) }
    table.send(Ball(0)) // serve the ball
    delay(1000) // delay 1 second
    coroutineContext.cancelChildren() // game over, cancel them
}

suspend fun player(name: String, table: Channel<Ball>) {
    for (ball in table) { // receive the ball in a loop
        ball.hits++
        println("$name $ball")
        delay(300) // wait a bit
        table.send(ball) // send the ball back
    }
}

*/

//output
//ping Ball(hits=1)
//pong Ball(hits=2)
//ping Ball(hits=3)
//pong Ball(hits=4)

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

//A ticker channel is a special channel that automatically sends a signal (Unit) at regular time intervals
//It is useful for: periodic tasks ,polling ,game loops ,refresh timers , scheduled processing
//ticker( delayMillis = 200, mode = TickerMode.FIXED_DELAY )
//Now ticker waits: 200 ms AFTER each receive  -> instead of fixed schedule.

/*

fun main() = runBlocking<Unit> {
    val tickerChannel = ticker(delayMillis = 200, initialDelayMillis = 0) // create a ticker channel
    var nextElement = withTimeoutOrNull(1) { tickerChannel.receive() }
    println("Initial element is available immediately: $nextElement") // no initial delay

    nextElement = withTimeoutOrNull(100) { tickerChannel.receive() } // all subsequent elements have 200ms delay
    println("Next element is not ready in 100 ms: $nextElement")

    nextElement = withTimeoutOrNull(120) { tickerChannel.receive() }
    println("Next element is ready in 200 ms: $nextElement")

    // Emulate large consumption delays
    println("Consumer pauses for 300ms")
    delay(300)
    // Next element is available immediately
    nextElement = withTimeoutOrNull(1) { tickerChannel.receive() }
    println("Next element is available immediately after large consumer delay: $nextElement")
    // Note that the pause between `receive` calls is taken into account and next element arrives faster
    nextElement = withTimeoutOrNull(120) { tickerChannel.receive() }
    println("Next element is ready in 100ms after consumer pause in 300ms: $nextElement")

    tickerChannel.cancel() // indicate that no more elements are needed
}

*/

//output
//Initial element is available immediately: kotlin.Unit
//Next element is not ready in 100 ms: null
//Next element is ready in 200 ms: kotlin.Unit
//Consumer pauses for 300ms
//Next element is available immediately after large consumer delay: kotlin.Unit
//Next element is ready in 100ms after consumer pause in 300ms: kotlin.Unit