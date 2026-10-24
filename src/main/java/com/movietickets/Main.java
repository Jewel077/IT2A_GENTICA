package com.movietickets;

import com.movietickets.dao.DatabaseInitializer;
import com.movietickets.dao.UserDao;
import com.movietickets.ui.Authentication;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DatabaseInitializer.initialize();

        Scanner scanner = new Scanner(System.in);
        UserDao userDao = new UserDao();

        Authentication auth = new Authentication(userDao, scanner);
        auth.start();
        scanner.close();
    }
}