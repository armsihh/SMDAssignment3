import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.i230786.R
import com.example.i230786.signinoptions
import com.example.i230786.splashscreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class logintest {

    @get:Rule
    val activityRule = ActivityScenarioRule(splashscreen::class.java)

    @Test

     fun loginFlowTest()
     {

         //sleep for splash screen
         Thread.sleep(3000)

         // switch account
         onView(withId(R.id.switchaccttxt)).perform(click())

         // type username and password
         onView(withId(R.id.usernamefield)).perform(typeText("testuser"), closeSoftKeyboard())
         onView(withId(R.id.passwordfield)).perform(typeText("password123"), closeSoftKeyboard())

         // click login
         onView(withId(R.id.loginbtn)).perform(click())

         // check if home screen visible
         onView(withId(R.id.homescreen)).check(matches(isDisplayed()))
     }

}
