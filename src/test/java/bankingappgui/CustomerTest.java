package bankingappgui;

import bankingappgui.users.*; 
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.io.File;


public class CustomerTest {
    
    private Customer customer;
    private ArrayList<Customer> dummyList;
    

    @BeforeEach
    void setUp()
    {
        dummyList = new ArrayList<>();
        
        File dir = new File("customersInformation");
        if(!dir.exists())
        {
            dir.mkdirs();
        }

        Manager manager = Manager.getInstance("admin", "admin");
        manager.addCustomer("bob", "password123", dummyList);

        customer = new Customer("bob", "password123", 2000);
    }

    // RepOK

    @Test
    void testValidCustomer()
    {
        assertTrue(customer.RepOk());
    }

    @Test
    void testNullConstructorUsernameFail()
    {
        assertThrows(IllegalArgumentException.class, () ->
                    new Customer(null, "123password", 2000));
    }

    @Test
    void testNullConstructorNullPasswordFail()
    {
        assertThrows(IllegalArgumentException.class, () ->
                    new Customer("bob", null, 2000));
    }

    @Test
    void testNullConstructorNegativeBalanceFail()
    {
        assertThrows(IllegalArgumentException.class, () ->
                    new Customer("Bob", "123password", -2.00));
    }

    // Customer Level
    void testSilverLevelUnder1000()
    {
        Customer c = new Customer("bob", "password", 9999.00);
        assertEquals("Silver", c.getCustomerLevel());
        assertTrue(c.RepOk());
    }

    void testGoldLevelBetween10000And20000()
    {
        Customer c = new Customer("bob", "password", 15000.00);
        assertEquals("Gold", c.getCustomerLevel());
        assertTrue(c.RepOk());
    }

    void testPlatinumLevel20000AndOver()
    {
        Customer c = new Customer("bob", "password", 20000.00);
        assertEquals("Platinum", c.getCustomerLevel());
        assertTrue(c.RepOk());
    }

    // Customer Withdrawal

    @Test
    void testWithdrawValidAmount() throws Exception
    {
        assertTrue(customer.withdraw(1000.00));
        assertEquals(1000.00, customer.getBalance(), 0.001);
        assertTrue(customer.RepOk());
    }

    
    @Test
    void testWithdrawEntireBalance() throws Exception
    {
        assertTrue(customer.withdraw(2000.00));
        assertEquals(0.00, customer.getBalance(), 0.001);
        assertTrue(customer.RepOk());
    }

    
    @Test
    void testWithdrawMoreThanBalance() throws Exception
    {
        // Should return false and not change
        assertFalse(customer.withdraw(5000.00));
        assertEquals(2000.00, customer.getBalance(), 0.001);
        assertTrue(customer.RepOk());
    }

    
    @Test
    void testWithdrawNegativeAmount() throws Exception
    {
        // Should return false
        assertFalse(customer.withdraw(-500.00));
        assertTrue(customer.RepOk());
    }

    @Test
    void testWithdrawLevelUpdate() throws Exception
    {
        // Test if level updates to silver
        Customer c = new Customer("bob", "password", 25000.00);
        assertEquals("Platinum", c.getCustomerLevel());
        c.withdraw(20000.00); // Drop to 5000, level changes to Silver
        assertEquals("Silver", c.getCustomerLevel());
        assertTrue(c.RepOk());
    }

    // Customer Deposit
    @Test
    void testDepositValidAmount() throws Exception
    {
        assertTrue(customer.deposit(1000.00));
        assertEquals(3000.00, customer.getBalance(), 0.001);
        assertTrue(customer.RepOk());
    }

    
    @Test
    void testDepositZero() throws Exception
    {
        // Should return false
        assertFalse(customer.deposit(0));
        assertEquals(2000.00, customer.getBalance(), 0.001);
        assertTrue(customer.RepOk());
    }

    
    @Test
    void testDepositNegative() throws Exception
    {
        // Should return false and not change
        assertFalse(customer.withdraw(-1000.00));
        assertTrue(customer.RepOk());
    }

    
    @Test
    void testDepositLevelUpdateToGold() throws Exception
    {
        customer.deposit(8000.00); // 2000 + 8000 = 10000, level changes to Gold
        assertEquals("Gold", customer.getCustomerLevel());
        assertTrue(customer.RepOk());
    }

    @Test
    void testDepositLevelUpdateToPlatinum() throws Exception
    {
        customer.deposit(18000.00); // 2000 + 18000 = 20000, level changes to Platinum
        assertEquals("Platinum", customer.getCustomerLevel());
        assertTrue(customer.RepOk());
    }
    
    // Customer Purchase
    @Test
    void testValidPurchase() throws Exception
    {
        assertTrue(customer.purchase(50.00));
        assertTrue(customer.RepOk());
    }

    @Test
    void testPurchaseBelowMinimum() throws Exception
    {
        // Should return false as purchase cannot be made
        assertFalse(customer.purchase(49.99));
        assertEquals(2000.00, customer.getBalance(), 0.001);
        assertTrue(customer.RepOk());
    }

    @Test
    void testPurchaseExceedingBalance() throws Exception
    {
        assertFalse(customer.purchase(10000.00));
        assertEquals(2000.00, customer.getBalance(), 0.001);
        assertTrue(customer.RepOk());
    }


    // toString

    @Test
    void testToStringFields()
    {
      String result = customer.toString();
      assertTrue(result.contains("bob"));
      assertTrue(result.contains("customer"));
      assertTrue(result.contains("2000"));  
    }

    @AfterEach
    void tearDown()
    {
        Manager manager = Manager.getInstance("admin", "admin");

        manager.deleteCustomer("bob", dummyList);

        customer = null;
        dummyList.clear();
    }

}
