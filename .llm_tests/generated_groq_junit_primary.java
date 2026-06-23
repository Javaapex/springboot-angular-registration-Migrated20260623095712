package com.wissensalt.test.sar;

import com.wissensalt.test.sar.AppAuditorAware;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AppAuditorAwareTest {

    @Mock
    private Authentication authentication;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private AppAuditorAware appAuditorAware;

    @BeforeEach
    public void setup() {
        SecurityContextHolder.setContext(null);
    }

    @Test
    public void testGetCurrentAuditor_AuthenticatedUser() {
        // Arrange
        when(authentication.getName()).thenReturn("testUser");
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);

        // Act
        Optional<String> auditor = appAuditorAware.getCurrentAuditor();

        // Assert
        assertEquals("testUser", auditor.get());
    }

    @Test
    public void testGetCurrentAuditor_UnauthenticatedUser() {
        // Arrange
        when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(null);

        // Act
        Optional<String> auditor = appAuditorAware.getCurrentAuditor();

        // Assert
        assertEquals("PUBLIC_USER", auditor.get());
    }

    @Test
    public void testGetCurrentAuditor_ExceptionThrown() {
        // Arrange
        when(SecurityContextHolder.getContext().getAuthentication()).thenThrow(new RuntimeException());

        // Act and Assert
        assertThrows(RuntimeException.class, appAuditorAware::getCurrentAuditor);
    }

    @Test
    public void testGetCurrentAuditor_NullAuthentication() {
        // Arrange
        when(SecurityContextHolder.getContext()).thenReturn(null);

        // Act
        Optional<String> auditor = appAuditorAware.getCurrentAuditor();

        // Assert
        assertEquals("PUBLIC_USER", auditor.get());
    }
}