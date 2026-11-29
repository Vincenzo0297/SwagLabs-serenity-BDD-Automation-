package starter.navigation;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.screenplay.Performable;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actions.Enter;
import net.serenitybdd.screenplay.ensure.Ensure;
import net.serenitybdd.screenplay.questions.Text;
import starter.fill.SwagLabsPath;

public class SwagLabsActions {

    public static Performable enterUserName(String userName) {
        return Task.where("{0} enter user password",
                actor -> {
                    actor.attemptsTo(
                            Enter.theValue(userName).into(SwagLabsPath.ENTER_USER_NAME)
                    );
                    actor.remember("userName", userName);
                    Serenity.recordReportData()
                            .withTitle("remember the user name")
                            .andContents(actor.recall("userName"));

                });
    }

    public static Performable enterUserPassword(String userPassword) {
        return Task.where("{0} enter user password",
                actor -> {
                    actor.attemptsTo(
                            Enter.theValue(userPassword).into(SwagLabsPath.ENTER_USER_PASSWORD)
                    );
                    actor.remember("userPassword", userPassword);
                    Serenity.recordReportData()
                            .withTitle("remember the user password")
                            .andContents(actor.recall("userPassword"));

                });
    }

    public static Performable selectProductCategory(String productCategory) {
        return Task.where("{0} select product category",
                actor -> {
                    actor.attemptsTo(
                            Click.on(SwagLabsPath.SELECT_PRODUCT_CATEGORY.of(productCategory))
                    );
                });
    }

    public static Performable enterPersonalFirstName(String personalFirstName) {
        return Task.where("{0} enter user first name",
                actor -> {
                    actor.attemptsTo(
                            Enter.theValue(personalFirstName).into(SwagLabsPath.ENTER_USER_FIRST_NAME)
                    );
                    actor.remember("personalFirstName", personalFirstName);
                    Serenity.recordReportData()
                            .withTitle("remember the personal first name")
                            .andContents(actor.recall("personalFirstName"));
                });
    }

    public static Performable enterPersoanLastName(String personalLastName) {
        return Task.where("{0} enter user last name",
                actor -> {
                    actor.attemptsTo(
                            Enter.theValue(personalLastName).into(SwagLabsPath.ENTER_USER_LAST_NAME)
                    );
                    actor.remember("personalLastName", personalLastName);
                    Serenity.recordReportData()
                            .withTitle("remember the personal last name")
                            .andContents(actor.recall("personalLastName"));
                });
    }

    public static Performable enterPersonalZipCode(String personalZipCode) {
        return Task.where("{0} enter user zip code",
                actor -> {
                    actor.attemptsTo(
                            Enter.theValue(personalZipCode).into(SwagLabsPath.ENTER_USER_ZIP_CODE)
                    );
                    actor.remember("personalZipCode", personalZipCode);
                    Serenity.recordReportData()
                            .withTitle("remember the personal zip code")
                            .andContents(actor.recall("personalZipCode"));
                });
    }

    public static Performable selecttheProduct(String selectProduct) {
        return Task.where("{0} validate the product price" + selectProduct,
                actor -> {
                    actor.attemptsTo(
                            Click.on(SwagLabsPath.SELECT_PRODUCT.of(selectProduct))
                    );
                });
    }

    public static Performable validatetheProductPrice() {
        return Task.where("{0} validates the product price",
                actor -> {
                    actor.attemptsTo(
                            Ensure.that(SwagLabsPath.VALIDATE_PRODUCT_PRICE).isDisplayed()
                    );
                    String validateProductPrice = Text.of(SwagLabsPath.VALIDATE_PRODUCT_PRICE).answeredBy(actor);
                    actor.remember("productPrice", validateProductPrice);
                    Serenity.recordReportData()
                            .withTitle("Product Price: " + validateProductPrice)
                            .andContents(validateProductPrice);
                });
    }
}

