package com.example.i230786

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import org.junit.Rule
import org.junit.Test

class navigationtest {

    @get:Rule
    val activityRule = ActivityScenarioRule(home::class.java)

    @Test
    fun navigationFlowTest() {


        // hoem to explore
        onView(withId(R.id.searchbtn)).perform(click())
        onView(withId(R.id.explorescreen)).check(matches(isDisplayed()))

        // explore to create post
        onView(withId(R.id.newpostbtn)).perform(click())
        onView(withId(R.id.createpostscreen)).check(matches(isDisplayed()))

        // cancel to explore
        onView(withId(R.id.cancelbtn)).perform(click())
        onView(withId(R.id.explorescreen)).check(matches(isDisplayed()))

        // explore to notif
        onView(withId(R.id.notifbtn)).perform(click())
        onView(withId(R.id.followingnotifscreen)).check(matches(isDisplayed()))

        //notif to acc
        onView(withId(R.id.myaccbtn)).perform(click())
        onView(withId(R.id.myaccountscreen)).check(matches(isDisplayed()))

        // back to hoenm
        onView(withId(R.id.homebtn)).perform(click())
        onView(withId(R.id.homescreen)).check(matches(isDisplayed()))
    }
}