package com.shopping.service;

import com.shopping.dao.UserDAO;
import com.shopping.model.User;
import com.shopping.util.PasswordUtil;
import com.shopping.util.ValidationUtil;

import java.util.List;

public class UserService {
    private final UserDAO userDAO = new UserDAO();

    public boolean register(User user) throws Exception {
        if (user == null || ValidationUtil.isBlank(user.getName())
                || user.getName().trim().length() > 120
                || !ValidationUtil.isValidEmail(user.getEmail())
                || !ValidationUtil.isRegistrationPassword(user.getPassword())) {
            throw new IllegalArgumentException("Enter a valid name, email, and password of 8 to 72 UTF-8 bytes.");
        }
        user.setName(user.getName().trim());
        user.setEmail(ValidationUtil.normalizeEmail(user.getEmail()));
        if (userDAO.emailExists(user.getEmail())) return false;
        user.setPassword(PasswordUtil.hash(user.getPassword()));
        user.setRole("CUSTOMER");
        return userDAO.register(user);
    }

    public User login(String email, String password) throws Exception {
        if (!ValidationUtil.isValidEmail(email) || password == null || password.isEmpty()) return null;
        User user = userDAO.findByEmail(ValidationUtil.normalizeEmail(email));
        if (user == null || !PasswordUtil.verify(password, user.getPassword())) return null;
        if (PasswordUtil.needsRehash(user.getPassword()) && PasswordUtil.canHashWithBCrypt(password)) {
            userDAO.updatePasswordHash(user.getId(), PasswordUtil.hash(password));
        }
        user.setPassword(null);
        return user;
    }

    public List<User> getCustomers() throws Exception { return userDAO.findAllCustomers(); }
}
