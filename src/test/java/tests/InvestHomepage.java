//package tests;
//
//import framework.config.Config;
//import org.openqa.selenium.By;
//import org.testng.annotations.Test;
//
//import static org.testng.Assert.assertTrue;
//
//public class InvestHomepage {
//
////  //*[@class='mobile-navigation-territory-selector']
//    //*[text()='Log in']
//
//    private static final String SITE = "https://www.investec.com";
//
//    @Test(description = "Navigate to investec UK")
//    public void sendTextAndClick() {
//        actions.open(SITE );
//        actions.click("(//*[@class='ids-icon ids-icon--sm '])[1]");
//        actions.click("//*[@title='About us']");
//
//        actions.sendText(By.id("password"), "SuperSecretPassword!");
//        actions.takeScreenshot("Credentials entered");
//        actions.click("css=button[type='submit']");
//        actions.takeScreenshot("After login");
//
//        assertTrue(actions.getText("id=flash").contains("You logged into a secure area!"));
//        assertTrue(actions.currentUrl().endsWith("/secure"));
//    }
//}
