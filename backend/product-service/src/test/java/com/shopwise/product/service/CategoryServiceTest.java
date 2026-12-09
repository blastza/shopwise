package com.shopwise.product.service;

import com.shopwise.product.dto.CategoryRequest;
import com.shopwise.product.dto.CategoryResponse;
import com.shopwise.product.exception.DuplicateResourceException;
import com.shopwise.product.model.Category;
import com.shopwise.product.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createCategory_shouldSaveAndReturnResponse_whenSlugIsUnique() {
        CategoryRequest request = new CategoryRequest();
        request.setName("Electronics");
        request.setSlug("electronics");
        request.setDescription("Gadgets and devices");

        UUID id = UUID.randomUUID();
        Category savedCategory = Category.builder()
                .id(id)
                .name("Electronics")
                .slug("electronics")
                .description("Gadgets and devices")
                .build();

        when(categoryRepository.existsBySlug("electronics")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(savedCategory);

        CategoryResponse response = categoryService.createCategory(request);

        assertThat(response.getId()).isEqualTo(id);
        assertThat(response.getName()).isEqualTo("Electronics");
        assertThat(response.getSlug()).isEqualTo("electronics");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategory_shouldThrowDuplicateResourceException_whenSlugExists() {
        CategoryRequest request = new CategoryRequest();
        request.setSlug("electronics");

        when(categoryRepository.existsBySlug("electronics")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("electronics");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getAllCategories_shouldReturnMappedList() {
        Category category = Category.builder()
                .id(UUID.randomUUID())
                .name("Books")
                .slug("books")
                .description("All books")
                .build();

        when(categoryRepository.findAll()).thenReturn(List.of(category));

        List<CategoryResponse> result = categoryService.getAllCategories();

        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).getSlug()).isEqualTo("books");
    }
}
