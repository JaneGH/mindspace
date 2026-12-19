package com.itclimb.mindspace

import android.content.Intent
import com.example.mindspace.MainActivity
import org.junit.Test

class MyTest {

    var savedAction: (() -> Unit)? = null

    inline fun execute(
        crossinline printNumberFun:()-> Unit,
    ) {
        printNumberFun()
    }

    fun printNumber() {
        for ( i in 0 until 10) {
            println(i)
        }
    }

    @Test
    fun fun3() {
        execute({
            for (i in 0 until 10){
                println("One")
                if (i==5) return@execute
            }
        })
        println("End")
    }

}