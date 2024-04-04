package controllers;

import dataAccess.ExternalTransactionRepository;
import dataAccess.UserRepository;
import models.ExternalTransactionEntity;
import models.UserEntity;
import services.CaptchaService;
import utils.annotations.Authorization;
import utils.constants.UserConstant;
import utils.generators.StringGenerator;
import utils.validation.StringValidator;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Optional;
import java.util.UUID;





@WebServlet(name = "WithDrawController", urlPatterns = "/withdraw")
@Authorization(role = "", isPublic = false)
public class WithDrawController extends BaseController {
    private CaptchaService captchaService;

    public void init() throws ServletException {
        this.captchaService = new CaptchaService();
    }


    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        UUID userId = (UUID) session.getAttribute(UserConstant.SESSION_USERID);

        try {
            UserRepository userRepository = new UserRepository();
            Optional<UserEntity> userOptional = userRepository.getUserById(userId);

            if (userOptional.isPresent()) {
                UserEntity user = userOptional.get();
                req.setAttribute("user", user);
                req.getRequestDispatcher("/pages/withdraw.jsp").forward(req, resp);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String amountStr = request.getParameter("amount");

        if (amountStr == null || amountStr.isEmpty()) {
            request.setAttribute("error", "Vui lòng nhập số tiền");
            request.getRequestDispatcher("/pages/withdraw.jsp").forward(request, response);
            return;
        }

        BigInteger amount;
        try {
            amount = new BigInteger(amountStr);
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Số tiền không hợp lệ");
            request.getRequestDispatcher("/pages/withdraw.jsp").forward(request, response);
            return;
        }


        if (amount.compareTo(BigInteger.ZERO) <= 0) {
            request.setAttribute("error", "Số tiền phải lớn hơn 0");
            request.getRequestDispatcher("/pages/withdraw.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession();
        UUID userId = (UUID) session.getAttribute(UserConstant.SESSION_USERID);

        UserRepository userRepository = new UserRepository();
        Optional<UserEntity> userOptional = userRepository.getUserById(userId);

        if (userOptional.isPresent()) {
            UserEntity user = userOptional.get();
            BigInteger balance = user.getBalance();

            if (amount.compareTo(balance) > 0) {
                request.setAttribute("error", "Số dư không đủ để thực hiện giao dịch");
                request.getRequestDispatcher("/pages/withdraw.jsp").forward(request, response);
                return;
            }
            BigInteger newBalance = balance.subtract(amount);
            user.setBalance(newBalance);
            userRepository.update(user);
        } else {
            // Nếu không tìm thấy thông tin người dùng, hiển thị thông báo lỗi
            request.setAttribute("error", "Không tìm thấy thông tin người dùng");
            request.getRequestDispatcher("/pages/withdraw.jsp").forward(request, response);
            return;
        }

        // Tạo đối tượng ExternalTransactionEntity và thiết lập thông tin
        ExternalTransactionEntity transaction = new ExternalTransactionEntity();
        transaction.setUserId(userId);
        transaction.setAmount(amount);

        // Lưu thông tin giao dịch vào cơ sở dữ liệu
        ExternalTransactionRepository transactionRepository = new ExternalTransactionRepository();
        transactionRepository.add(transaction);

        // Đặt thông báo thành công vào request và hiển thị trên trang withdraw.jsp
        request.setAttribute("success", "Rút tiền thành công");
        request.getRequestDispatcher("/pages/withdraw.jsp").forward(request, response);
    }
}