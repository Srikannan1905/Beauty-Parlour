package com.example.beauty.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object exception = request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        
        int statusCode = 500;
        String errorTitle = "Something went wrong";
        String errorMessage = "An unexpected error occurred. Please try again later.";
        
        if (status != null) {
            statusCode = Integer.parseInt(status.toString());
            
            switch (statusCode) {
                case 400:
                    errorTitle = "Bad Request";
                    errorMessage = "The request could not be understood by the server.";
                    break;
                case 401:
                    errorTitle = "Authentication Required";
                    errorMessage = "Please login to access this page.";
                    break;
                case 403:
                    errorTitle = "Access Denied";
                    errorMessage = "You don't have permission to access this resource.";
                    break;
                case 404:
                    errorTitle = "Page Not Found";
                    errorMessage = "The page you're looking for doesn't exist or has been moved.";
                    break;
                case 405:
                    errorTitle = "Method Not Allowed";
                    errorMessage = "The requested method is not supported for this resource.";
                    break;
                case 500:
                    errorTitle = "Internal Server Error";
                    errorMessage = "Something went wrong on our end. Please try again later.";
                    break;
                case 503:
                    errorTitle = "Service Unavailable";
                    errorMessage = "The service is temporarily unavailable. Please try again later.";
                    break;
                default:
                    errorTitle = "Error " + statusCode;
                    errorMessage = message != null ? message.toString() : "An error occurred.";
            }
        }
        
        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorMessage", errorMessage);
        
        return "error";
    }
}


