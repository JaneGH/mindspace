package com.itclimb.mindspace

import org.junit.Test

class MyTest {
    @Test
    fun runMyTest() {
        open class Animal

        class Cat : Animal()

        class Dog : Animal()

        val cats: MutableList<Cat> = mutableListOf()

        val animals: List<Animal> = cats

      //  val animals: MutableList<Animal> = cats
    }

}