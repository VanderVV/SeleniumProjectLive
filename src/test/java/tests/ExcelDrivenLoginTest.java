package tests;

import framework.base.BaseTest;
import framework.config.Config;
import framework.config.Secrets;
import framework.utils.ExcelReader;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;


@Epic("Framework")
@Feature("Data-driven tests (Excel)")
public class ExcelDrivenLoginTest extends BaseTest {

    private static final String SITE = Config.urlOf("saucedemo");

    @DataProvider(name = "excelLoginUsers", parallel = true)
    public Object[][] excelLoginUsers() {
        return ExcelReader.readSelected("testdata/login_users.xlsx");
    }

    @Test(dataProvider = "excelLoginUsers")
    public void loginScenariosFromExcel(String testId, String description, String userKey, String passwordKey,
                                        String expected, String expectedText) {
        Allure.getLifecycle().updateTestCase(testCase -> testCase.setName("TC" + testId + " - " + description));

        actions.open(SITE);
        actions.sendSecret("id=user-name", Secrets.get(userKey));
        actions.sendSecret("id=password", Secrets.get(passwordKey));
        actions.click("id=login-button");

        if (expected.equals("success")) {
            assertEquals(actions.getText("css=.title"), expectedText);
            assertTrue(actions.currentUrl().endsWith("/inventory.html"), "Should land on the inventory page");
        } else {
            assertTrue(actions.getText("css=[data-test='error']").contains(expectedText),
                    "Error message should contain: " + expectedText);
        }
    }
}
