package com.app.service;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
public class RazorpayService {
    
    @Value("${razorpay.key.id}")
    private String keyId;
    
    @Value("${razorpay.key.secret}")
    private String keySecret;
    
    private RazorpayClient getRazorpayClient() throws RazorpayException {
        return new RazorpayClient(keyId, keySecret);
    }
    
    public String createOrder(Integer amount) throws Exception {
        try {
            RazorpayClient razorpay = getRazorpayClient();
            
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount * 100); // amount in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "visa_app_" + System.currentTimeMillis());
            
            Order order = razorpay.orders.create(orderRequest);
            return order.get("id");
            
        } catch (RazorpayException e) {
            throw new Exception("Failed to create Razorpay order: " + e.getMessage());
        }
    }
    
    public boolean verifyPaymentSignature(String paymentId, String orderId, String signature) {
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", orderId);
            options.put("razorpay_payment_id", paymentId);
            options.put("razorpay_signature", signature);
            
            return Utils.verifyPaymentSignature(options, keySecret);
            
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean refundPayment(String paymentId, Integer amount) {
        try {
            RazorpayClient razorpay = getRazorpayClient();
            
            JSONObject refundRequest = new JSONObject();
            refundRequest.put("amount", amount * 100); // amount in paise
            
            razorpay.payments.refund(paymentId, refundRequest);
            return true;
            
        } catch (Exception e) {
            return false;
        }
    }
}