package controllers;


import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dataAccess.RoleRepository;
import dataAccess.UserRepository;
import models.RoleEntity;
import models.UserEntity;
import utils.annotations.Authorization;
import utils.validation.NumberValidator;
import utils.validation.StringValidator;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.reflect.Array;
import java.util.*;

@WebServlet(name = "AdminAccountDetailController", urlPatterns = "/admin/account/detail")
@Authorization(role = "ADMIN", isPublic = false)
public class AdminAccountDetailController extends BaseController {
    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        super.init();
        this.userRepository = new UserRepository();
        this.roleRepository = new RoleRepository();
        this.gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String userIdRequest = req.getParameter("id");
        String userNameRequest = req.getParameter("uname");

        RequestDispatcher dispatcher = req.getRequestDispatcher("/pages/admin/admin_account-detail.jsp");

        if (StringValidator.isNullOrBlank(userIdRequest) && StringValidator.isNullOrBlank(userNameRequest)) {
            req.setAttribute("ERROR_NOTFOUND", true);
            dispatcher.forward(req, resp);
            return;
        }

        Optional<UserEntity> optionalUserEntity = isUserOrId(userIdRequest, userNameRequest);

        if (optionalUserEntity.isEmpty()) {
            req.setAttribute("ERROR_NOTFOUND", true);
            dispatcher.forward(req, resp);
            return;
        }

        Optional<List<RoleEntity>> roleEntities = roleRepository.getAllRole();
        if (roleEntities.isEmpty()) {
            req.setAttribute("ERROR_NOTFOUND", true);
            dispatcher.forward(req, resp);
            return;
        }

        UserEntity userEntity = optionalUserEntity.get();
        Optional<Set<RoleEntity>> userRole = roleRepository
                .getRoleByUserId(userEntity.getId());

        if (userRole.isEmpty()) {
            req.setAttribute("ERROR_NOTFOUND", true);
            dispatcher.forward(req, resp);
            return;
        }

        req.setAttribute("VAR_USERID", userEntity.getId());
        req.setAttribute("VAR_USERNAME", userEntity.getUsername());
        req.setAttribute("VAR_EMAIL", userEntity.getEmail());
        req.setAttribute("VAR_FULLNAME", userEntity.getFullName());
        req.setAttribute("VAR_PHONE", userEntity.getPhoneNumber());
        req.setAttribute("VAR_ADDRESS", userEntity.getAddress());
        req.setAttribute("VAR_STATUS", userEntity.getStatus());
        req.setAttribute("VAR_BALANCE", userEntity.getBalance());
        req.setAttribute("VAR_CREATEDATE", userEntity.getCreateAt());
        req.setAttribute("VAR_RATE", userEntity.getRating());

        req.setAttribute("ROLES", roleEntities.get());
        req.setAttribute("USER_ROLES", userRole.get());

        dispatcher.forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        JsonObject jsonObject = new JsonObject();

        String userIdRequest = req.getParameter("uid");
        String fullNameRequest = req.getParameter("fullname");
        String phoneRequest = req.getParameter("phonenumber");
        String addressRequest = req.getParameter("address");
        String statusRequest = req.getParameter("status");
        String rateRequest = req.getParameter("rate");
        try {
            if (StringValidator.isNullOrBlank(userIdRequest) || !StringValidator.isUUID(userIdRequest)) {
                resp.setStatus(400);
                jsonObject.addProperty("code", 400);
                jsonObject.addProperty("message", "Id không hợp lệ!");
                resp.getWriter().write(gson.toJson(jsonObject));
                return;
            }

            if (StringValidator.isNullOrBlank(fullNameRequest)) {
                resp.setStatus(400);
                jsonObject.addProperty("code", 400);
                jsonObject.addProperty("message", "Họ và tên không được để trống!");
                resp.getWriter().write(gson.toJson(jsonObject));
                return;
            }

            if (StringValidator.isNullOrBlank(statusRequest) || !isValidStatus(statusRequest)) {
                resp.setStatus(400);
                jsonObject.addProperty("code", 400);
                jsonObject.addProperty("message", "Trạng thái hợp lệ!");
                resp.getWriter().write(gson.toJson(jsonObject));
                return;
            }


            UUID userId = UUID.fromString(userIdRequest);
            short status = Short.parseShort(statusRequest);

            Optional<UserEntity> optionalUserEntity = userRepository
                    .getUserById(userId);

            if (optionalUserEntity.isEmpty()) {
                resp.setStatus(400);
                jsonObject.addProperty("code", 400);
                jsonObject.addProperty("message", "Không tìm thấy người dùng!");
                resp.getWriter().write(gson.toJson(jsonObject));
                return;
            }

            UserEntity userEntity = optionalUserEntity.get();
            userEntity.setFullName(fullNameRequest);
            userEntity.setPhoneNumber(phoneRequest);
            userEntity.setAddress(addressRequest);
            userEntity.setStatus(status);

            userRepository.update(userEntity);
            resp.setStatus(200);
            jsonObject.addProperty("code", 200);
            jsonObject.addProperty("message", "Cập nhật thành công!");
            resp.getWriter().write(gson.toJson(jsonObject));
        } catch (Exception e) {
            resp.setStatus(400);
            jsonObject.addProperty("code", 400);
            jsonObject.addProperty("message", "Cập nhật không thành công!");
            resp.getWriter().write(gson.toJson(jsonObject));
        }
    }

    private Optional<UserEntity> isUserOrId(String uid, String uname) {
        if (!StringValidator.isNullOrBlank(uid)) {
            return userRepository
                    .getUserById(UUID.fromString(uid));
        }

        if (!StringValidator.isNullOrBlank(uname)) {
            return userRepository
                    .getUserByUsername(uname);
        }

        return Optional.empty();
    }

    private boolean isValidStatus(String status) {
        short[] validStatus = new short[]{1, 2, 3};
        try {
            short checkStatus = Short.parseShort(status);
            for (short validStatusElement : validStatus) {
                if (validStatusElement == checkStatus) {
                    return true;
                }
            }

            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
