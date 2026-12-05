package com.example.flightmanagementsystem.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;

/**
 * Turns errors into a readable message on the page instead of an error page.
 *
 * When a service rejects an operation (IllegalArgumentException / IllegalStateException),
 * the user is sent back to the form (or to the list) and the message is shown at the top
 * of the page. The message travels in a "flash attribute": it is kept in the session for
 * exactly one request, so it shows once after the redirect and is gone after a reload.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Business rules: unknown reference, duplicate, capacity, forbidden delete, ... */
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ModelAndView handleBusinessRule(RuntimeException e, HttpServletRequest request) {
        HttpStatus status = e instanceof IllegalStateException ? HttpStatus.CONFLICT : HttpStatus.BAD_REQUEST;
        return backWithError(e.getMessage(), status, request);
    }

    /** A form field that is missing or cannot be converted (text in a number field, ...). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ModelAndView handleWrongType(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        return backWithError("Please enter a valid value for '" + e.getName() + "'.", HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ModelAndView handleMissingField(MissingServletRequestParameterException e, HttpServletRequest request) {
        return backWithError("Please fill in '" + e.getParameterName() + "'.", HttpStatus.BAD_REQUEST, request);
    }

    /** MySQL refused the change, e.g. a foreign key still points to the row. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView handleIntegrity(DataIntegrityViolationException e, HttpServletRequest request) {
        log.warn("Database rejected the operation", e);
        return backWithError("This is not possible because other data still depends on it, "
                + "or the value is already in use.", HttpStatus.CONFLICT, request);
    }

    /** Any other database problem, e.g. MySQL is not reachable. */
    @ExceptionHandler(DataAccessException.class)
    public ModelAndView handleDatabase(DataAccessException e, HttpServletRequest request) {
        log.error("Database error", e);
        return backWithError("The database could not complete the operation. Please try again.",
                HttpStatus.SERVICE_UNAVAILABLE, request);
    }

    private ModelAndView backWithError(String message, HttpStatus status, HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String target = redirectTarget(request.getMethod(), path, request.getContextPath(),
                request.getHeader("Referer"));

        // A failing page must not redirect to itself (endless loop): show the error page instead.
        if ("GET".equalsIgnoreCase(request.getMethod()) && path.equals(target)) {
            ModelAndView page = new ModelAndView("error");
            page.addObject("message", message);
            page.setStatus(status);
            return page;
        }

        FlashMap flash = RequestContextUtils.getOutputFlashMap(request);
        flash.put("errorMessage", message);
        return new ModelAndView("redirect:" + target);
    }

    /**
     * Where to send the user after an error.
     * POST (form submitted or delete clicked): back to the page the form was on, so the
     * user can correct it. GET (e.g. a details page of a deleted entry): the list page of
     * that entity, which is the first part of the URL ("/airplanes/abc/edit" -> "/airplanes").
     */
    static String redirectTarget(String method, String path, String contextPath, String referer) {
        String target = firstSegment(path);
        if ("POST".equalsIgnoreCase(method) && referer != null) {
            try {
                URI uri = URI.create(referer);
                String refPath = uri.getRawPath();
                if (refPath != null && !contextPath.isEmpty() && refPath.startsWith(contextPath)) {
                    refPath = refPath.substring(contextPath.length());
                }
                // only the path is used, never the host, so nobody can redirect users to another site
                if (refPath != null && refPath.startsWith("/") && !refPath.startsWith("//")) {
                    target = refPath + (uri.getRawQuery() != null ? "?" + uri.getRawQuery() : "");
                }
            } catch (IllegalArgumentException ignored) {
                // malformed Referer header: keep the list page
            }
        }
        return target;
    }

    private static String firstSegment(String path) {
        int next = path.indexOf('/', 1);
        return next < 0 ? path : path.substring(0, next);
    }
}
