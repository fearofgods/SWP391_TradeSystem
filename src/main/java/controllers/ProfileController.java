package controllers;

import dataAccess.UserRepository;
import models.UserEntity;
import utils.annotations.Authorization;
import utils.constants.UserConstant;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@WebServlet(name = "ProfileController", urlPatterns = "/profile")
@Authorization(role = "", isPublic = false)
public class ProfileController extends BaseController {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        UUID userId = (UUID) session.getAttribute(UserConstant.SESSION_USERID);

        try {
            UserRepository userRepository = new UserRepository();
            Optional<UserEntity> userOptional = userRepository.getUserById(userId);

            if (userOptional.isPresent()) {
                UserEntity user = userOptional.get();
                req.setAttribute("user", user);
                req.getRequestDispatcher("/pages/profile.jsp").forward(req, resp);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        UUID userId = (UUID) session.getAttribute(UserConstant.SESSION_USERID);
        try {
            UserRepository userRepository = new UserRepository();
            Optional<UserEntity> userOptional = userRepository.getUserById(userId);

            if (userOptional.isPresent()) {
                UserEntity user = userOptional.get();

//                String username = req.getParameter("username");
                String fullname = req.getParameter("fullname");
                String phone_number = req.getParameter("phone_number");
                String  account_number = req.getParameter("account_number");
                String bank = req.getParameter("bank");

//                user.setUsername(username);
                user.setFullName(fullname);
                user.setPhoneNumber(phone_number);
                user.setAccount_number(account_number);
                user.setBank(bank);


                userRepository.updateUserProfile(userId, user.getUsername(), fullname,phone_number,account_number,bank);

                resp.sendRedirect("profile");
            }
        } catch (Exception e) {
            e.printStackTrace();

        }
    }
}







