package com.gradlemedium206.notification.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gradlemedium206.notification.dto.TemplateRequest;
import com.gradlemedium206.notification.model.NotificationChannel;
import com.gradlemedium206.notification.model.NotificationTemplate;
import com.gradlemedium206.notification.repository.NotificationTemplateRepository;

public class TemplateServiceTest {

    @Mock
    private NotificationTemplateRepository templateRepository;

    @InjectMocks
    private TemplateService templateService;

    @Captor
    private ArgumentCaptor<NotificationTemplate> templateCaptor;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCreateTemplate() {
        // Arrange
        TemplateRequest request = new TemplateRequest(
                "welcome_email",
                NotificationChannel.EMAIL,
                "Welcome to our platform",
                "Hello ${name}, welcome to our platform!",
                true
        );

        when(templateRepository.existsByName("welcome_email")).thenReturn(false);
        when(templateRepository.save(any(NotificationTemplate.class))).thenAnswer(invocation -> {
            NotificationTemplate template = invocation.getArgument(0);
            template.setId(1L);
            return template;
        });

        // Act
        NotificationTemplate result = templateService.createTemplate(request);

        // Assert
        verify(templateRepository).save(templateCaptor.capture());
        NotificationTemplate savedTemplate = templateCaptor.getValue();

        assertEquals("welcome_email", savedTemplate.getName());
        assertEquals(NotificationChannel.EMAIL, savedTemplate.getChannel());
        assertEquals("Welcome to our platform", savedTemplate.getSubject());
        assertEquals("Hello ${name}, welcome to our platform!", savedTemplate.getContent());
        assertTrue(savedTemplate.getIsActive());
        assertEquals(1, savedTemplate.getVariables().size());
        assertTrue(savedTemplate.getVariables().contains("name"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testCreateTemplate_NameAlreadyExists() {
        // Arrange
        TemplateRequest request = new TemplateRequest(
                "existing_template",
                NotificationChannel.EMAIL,
                "Subject",
                "Content",
                false
        );

        when(templateRepository.existsByName("existing_template")).thenReturn(true);

        // Act - should throw exception
        templateService.createTemplate(request);
        
        // Assert
        verify(templateRepository, never()).save(any(NotificationTemplate.class));
    }

    @Test
    public void testUpdateTemplate() {
        // Arrange
        Long templateId = 1L;
        
        NotificationTemplate existingTemplate = new NotificationTemplate(
                "old_name",
                NotificationChannel.SMS,
                "Old subject",
                "Old content ${var1}"
        );
        existingTemplate.setId(templateId);
        
        TemplateRequest request = new TemplateRequest(
                "updated_name",
                NotificationChannel.EMAIL,
                "Updated subject",
                "Updated content with ${var1} and ${var2}",
                true
        );

        when(templateRepository.findById(templateId)).thenReturn(Optional.of(existingTemplate));
        when(templateRepository.existsByName("updated_name")).thenReturn(false);
        when(templateRepository.save(any(NotificationTemplate.class))).thenReturn(existingTemplate);

        // Act
        NotificationTemplate result = templateService.updateTemplate(templateId, request);

        // Assert
        verify(templateRepository).save(templateCaptor.capture());
        NotificationTemplate savedTemplate = templateCaptor.getValue();

        assertEquals("updated_name", savedTemplate.getName());
        assertEquals(NotificationChannel.EMAIL, savedTemplate.getChannel());
        assertEquals("Updated subject", savedTemplate.getSubject());
        assertEquals("Updated content with ${var1} and ${var2}", savedTemplate.getContent());
        assertTrue(savedTemplate.getIsActive());
        assertEquals(2, savedTemplate.getVariables().size());
        assertTrue(savedTemplate.getVariables().contains("var1"));
        assertTrue(savedTemplate.getVariables().contains("var2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUpdateTemplate_TemplateNotFound() {
        // Arrange
        Long templateId = 999L;
        TemplateRequest request = new TemplateRequest(
                "new_name",
                NotificationChannel.EMAIL,
                "Subject",
                "Content",
                false
        );

        when(templateRepository.findById(templateId)).thenReturn(Optional.empty());

        // Act - should throw exception
        templateService.updateTemplate(templateId, request);
        
        // Assert
        verify(templateRepository, never()).save(any(NotificationTemplate.class));
    }

    @Test
    public void testGetTemplate() {
        // Arrange
        String name = "welcome_email";
        NotificationChannel channel = NotificationChannel.EMAIL;
        
        NotificationTemplate template = new NotificationTemplate(
                name,
                channel,
                "Welcome Subject",
                "Welcome Content"
        );
        
        when(templateRepository.findByName(name)).thenReturn(Optional.of(template));

        // Act
        Optional<NotificationTemplate> result = templateService.getTemplate(name, channel);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(name, result.get().getName());
        assertEquals(channel, result.get().getChannel());
    }

    @Test
    public void testGetTemplate_WrongChannel() {
        // Arrange
        String name = "welcome_email";
        NotificationChannel actualChannel = NotificationChannel.EMAIL;
        NotificationChannel requestedChannel = NotificationChannel.SMS;
        
        NotificationTemplate template = new NotificationTemplate(
                name,
                actualChannel,
                "Welcome Subject",
                "Welcome Content"
        );
        
        when(templateRepository.findByName(name)).thenReturn(Optional.of(template));

        // Act
        Optional<NotificationTemplate> result = templateService.getTemplate(name, requestedChannel);

        // Assert
        assertFalse(result.isPresent());
    }

    @Test
    public void testProcessTemplate() {
        // Arrange
        NotificationTemplate template = new NotificationTemplate(
                "test_template",
                NotificationChannel.EMAIL,
                "Hello ${name}",
                "Hello ${name}, your order #${orderId} has been ${status}."
        );
        
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", "John");
        variables.put("orderId", "12345");
        variables.put("status", "confirmed");

        // Act
        String result = templateService.processTemplate(template, variables);

        // Assert
        assertEquals("Hello John, your order #12345 has been confirmed.", result);
    }

    @Test
    public void testProcessTemplate_MissingVariables() {
        // Arrange
        NotificationTemplate template = new NotificationTemplate(
                "test_template",
                NotificationChannel.EMAIL,
                "Hello",
                "Hello ${name}, your order #${orderId} has been ${status}."
        );
        
        Map<String, Object> variables = new HashMap<>();
        variables.put("name", "John");
        // Deliberately missing orderId and status

        // Act
        String result = templateService.processTemplate(template, variables);

        // Assert
        assertEquals("Hello John, your order # has been .", result);
    }

    @Test
    public void testDeleteTemplate() {
        // Arrange
        Long templateId = 1L;
        when(templateRepository.existsById(templateId)).thenReturn(true);

        // Act
        boolean result = templateService.deleteTemplate(templateId);

        // Assert
        assertTrue(result);
        verify(templateRepository, times(1)).deleteById(templateId);
    }

    @Test
    public void testDeleteTemplate_NotFound() {
        // Arrange
        Long templateId = 999L;
        when(templateRepository.existsById(templateId)).thenReturn(false);

        // Act
        boolean result = templateService.deleteTemplate(templateId);

        // Assert
        assertFalse(result);
        verify(templateRepository, never()).deleteById(templateId);
    }
}