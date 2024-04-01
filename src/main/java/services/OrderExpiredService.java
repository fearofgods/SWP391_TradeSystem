package services;

import dataAccess.*;
import dtos.TransactionQueueDto;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import models.InternalTransactionEntity;
import models.JobEntity;
import models.OrderEntity;
import models.ProductEntity;
import utils.constants.OrderConstant;
import utils.constants.TransactionConstant;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;

@WebListener("OrderExpiredService")
public class OrderExpiredService implements ServletContextListener {

    private final int THREAD_DELAY = 1_800_000;
    private final OrderRepository orderRepository;
    private final JobRepository jobRepository;

    private InternalTransactionRepository internalTransactionRepository;

    public OrderExpiredService() {
        this.internalTransactionRepository = new InternalTransactionRepository();
        this.jobRepository = new JobRepository();
        this.orderRepository = new OrderRepository();
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("OrderExpiredService is running!");

        Thread orderExpirationThread = new Thread(() -> {

            while (true) {
                try {
                    LocalDateTime currentDateTime = LocalDateTime.now();
                    boolean isDone = jobRepository.getJobToday();
                    if (currentDateTime.getHour() >= 3 && !isDone) {
                        JobEntity jobEntity = JobEntity.builder()
                                .id(UUID.randomUUID())
                                .jobName("OrderExp")
                                .build();
                        boolean success = jobRepository.add(jobEntity);

                        List<OrderEntity> expiredOrders = orderRepository.getExpiredOrders();

                        for (OrderEntity order : expiredOrders) {
                            if (order.getStatus() == OrderConstant.ORDER_CHECKING) {
                                ProductRepository productRepository = new ProductRepository();
                                UserRepository userRepository = new UserRepository();

                                UUID productId = order.getProductId();

                                // Truy vấn thông tin sản phẩm từ cơ sở dữ liệu dựa trên productId
                                Optional<ProductEntity> optionalProductEntity = productRepository.getProductById(productId);

                                if (optionalProductEntity.isPresent()) {
                                    ProductEntity product = optionalProductEntity.get();
                                    UUID UserIdOfProduct = product.getUserId();

                                    BigInteger needToRefund = product.getPrice();
                                    //Nếu người bán chịu phí
                                    if (product.isSeller()) {
                                        needToRefund = needToRefund.subtract(order.getFee());
                                    }

                                    //Tạo giao dịch trả tiền cho người bán
                                    InternalTransactionEntity cancelOrder = InternalTransactionEntity.builder()
                                            .id(UUID.randomUUID())
                                            .to(UserIdOfProduct)
                                            .amount(needToRefund)
                                            .description("Trả tiền đơn trung gian thành công!")
                                            .status(TransactionConstant.INTERNAL_ADD)
                                            .build();

                                    order.setStatus(OrderConstant.ORDER_SUCCESS);
                                    orderRepository.update(order);


                                    System.out.println("Need to refund::"+needToRefund);
                                    internalTransactionRepository.add(cancelOrder);

                                    ServletContext context = sce.getServletContext();
                                    Queue<TransactionQueueDto> transactionQueue = (Queue<TransactionQueueDto>) context
                                            .getAttribute("transaction_queue");
                                    transactionQueue.add(new TransactionQueueDto(UserIdOfProduct, "ADD_AM", needToRefund));

                                } else {
                                    System.out.println("Product not found for order with productId: ");
                                }
                            }
                        }
                    }

                    try {
                        Thread.sleep(THREAD_DELAY);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }catch (Exception e){
                    e.printStackTrace();
                }
//                startJobScheduler();
            }
        });

        orderExpirationThread.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Transaction queue destroyed");
        ServletContext context = sce.getServletContext();
        context.setAttribute("transaction_queue", null);
    }

}

