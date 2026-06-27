package com.company.dao;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.company.util.DBUtil;

class UserDaoImpTest {

    @Test
    void validUserReturnsUserWhenSeeded() {
        UserDaoImp dao = new UserDaoImp();
        dao.addUser(new User("demo", "demo@example.com", "demo123"));

        User user = dao.isValidUser("demo", "demo123");
        assertNotNull(user);
    }

    @Test
    void invalidUserReturnsNull() {
        UserDaoImp dao = new UserDaoImp();
        User user = dao.isValidUser("does-not-exist", "wrong-password");
        assertNull(user);
    }

    @Test
    void demoLoginStillWorksWhenSeedDataIsMissing() throws Exception {
        try (Connection connection = DBUtil.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("DELETE FROM customer");
        }

        UserDaoImp dao = new UserDaoImp();
        User user = dao.isValidUser("demo", "demo123");
        assertNotNull(user);
    }

    @Test
    void fallbackDatabaseInitializesFoodCatalog() throws Exception {
        FoodDao foodDao = new FoodDao();
        List<FoodList> foodList = foodDao.displayFood();

        assertNotNull(foodList);
        assertTrue(foodList.size() > 0, "Fallback DB should seed food items for the home page");
    }
}
