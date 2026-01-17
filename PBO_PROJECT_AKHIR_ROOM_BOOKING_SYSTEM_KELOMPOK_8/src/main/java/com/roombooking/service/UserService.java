package com.roombooking.service;

import com.roombooking.dao.UserDAO;
import com.roombooking.model.User;
import com.roombooking.model.enums.UserRole;

public class UserService {

    private UserDAO userDAO = new UserDAO();

    public User login(String email, String password) {
        User user = userDAO.findByEmailAndPassword(email, password);
        if (user == null) {
            throw new RuntimeException("Email or password incorrect");
        }
        return user;
    }

    public void register(String email, String name, String phone, String password) {

        if (userDAO.emailExists(email)) {
            throw new RuntimeException("Email already registered");
        }

        if (userDAO.phoneExists(phone)) {
            throw new RuntimeException("Phone number already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPhoneNumber(phone);
        user.setPassword(password);
        user.setRole(UserRole.CUSTOMER);

        boolean success = userDAO.save(user);
        if (!success) {
            throw new RuntimeException("Register failed");
        }
    }

    public void registerAutoPassword(String email, String name, String phone) {

        if (name.length() < 4) {
            throw new RuntimeException("Name must be at least 4 characters");
        }

        if (phone.length() < 4) {
            throw new RuntimeException("Phone number must be at least 4 digits");
        }

        if (userDAO.emailExists(email)) {
            throw new RuntimeException("Email already registered");
        }

        if (userDAO.phoneExists(phone)) {
            throw new RuntimeException("Phone already registered");
        }

        String password = name.substring(0, 4).toLowerCase() +
                phone.substring(phone.length() - 4);

        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setPhoneNumber(phone);
        user.setPassword(password);
        user.setRole(UserRole.CUSTOMER);

        if (!userDAO.save(user)) {
            throw new RuntimeException("Register failed");
        }
    }

}