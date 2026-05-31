from pathlib import Path
import re

base = Path('BackEnd_SpringBoot/src/main/java/SpringBootBE/BackEnd')
controllers = list((base / 'controller').glob('*.java'))
for file in controllers:
    text = file.read_text(encoding='utf-8')
    new = re.sub(r'@RequestBody\s+', '@Valid @RequestBody ', text)
    if new != text:
        if '@Valid' in new and 'import jakarta.validation.Valid;' not in new:
            lines = new.splitlines(keepends=True)
            insert_at = 0
            for i, line in enumerate(lines):
                if line.startswith('import '):
                    insert_at = i + 1
            lines.insert(insert_at, 'import jakarta.validation.Valid;\n')
            new = ''.join(lines)
        file.write_text(new, encoding='utf-8')
        print('patched', file)

annotations = {
    'Course.java': {
        'imports': ['jakarta.validation.constraints.NotBlank', 'jakarta.validation.constraints.NotNull', 'jakarta.validation.constraints.Positive'],
        'fields': {
            'private String courseName;': '@NotBlank\n    private String courseName;',
            'private String description;': '@NotBlank\n    private String description;',
            'private Category category;': '@NotNull\n    private Category category;',
            'private BigDecimal price;': '@NotNull\n    @Positive\n    private BigDecimal price;',
        }
    },
    'Category.java': {
        'imports': ['jakarta.validation.constraints.NotBlank'],
        'fields': {
            'private String categoryName;': '@NotBlank\n    private String categoryName;',
        }
    },
    'Lesson.java': {
        'imports': ['jakarta.validation.constraints.NotBlank', 'jakarta.validation.constraints.NotNull', 'jakarta.validation.constraints.Positive'],
        'fields': {
            'private Course course;': '@NotNull\n    private Course course;',
            'private String lessonTitle;': '@NotBlank\n    private String lessonTitle;',
            'private String videoURL;': '@NotBlank\n    private String videoURL;',
            'private Integer duration;': '@NotNull\n    @Positive\n    private Integer duration;',
            'private Integer orderIndex;': '@NotNull\n    @Positive\n    private Integer orderIndex;',
        }
    },
    'Wishlist.java': {
        'imports': ['jakarta.validation.constraints.NotNull'],
        'fields': {
            'private User user;': '@NotNull\n    private User user;',
            'private Course course;': '@NotNull\n    private Course course;',
        }
    },
    'Order.java': {
        'imports': ['jakarta.validation.constraints.NotNull', 'jakarta.validation.constraints.Positive'],
        'fields': {
            'private User user;': '@NotNull\n    private User user;',
            'private BigDecimal totalAmount;': '@NotNull\n    @Positive\n    private BigDecimal totalAmount;',
            'private OrderStatus status;': '@NotNull\n    private OrderStatus status;',
        }
    },
    'OrderDetail.java': {
        'imports': ['jakarta.validation.constraints.NotNull'],
        'fields': {
            'private Order order;': '@NotNull\n    private Order order;',
            'private Course course;': '@NotNull\n    private Course course;',
        }
    },
    'Enrollment.java': {
        'imports': ['jakarta.validation.constraints.NotNull'],
        'fields': {
            'private User user;': '@NotNull\n    private User user;',
            'private Course course;': '@NotNull\n    private Course course;',
        }
    },
    'Review.java': {
        'imports': ['jakarta.validation.constraints.NotBlank', 'jakarta.validation.constraints.NotNull', 'jakarta.validation.constraints.Max', 'jakarta.validation.constraints.Min'],
        'fields': {
            'private User user;': '@NotNull\n    private User user;',
            'private Course course;': '@NotNull\n    private Course course;',
            'private Integer rating;': '@NotNull\n    @Min(1)\n    @Max(5)\n    private Integer rating;',
            'private String comment;': '@NotBlank\n    private String comment;',
        }
    },
    'LessonProgress.java': {
        'imports': ['jakarta.validation.constraints.NotNull', 'jakarta.validation.constraints.DecimalMin', 'jakarta.validation.constraints.DecimalMax'],
        'fields': {
            'private Enrollment enrollment;': '@NotNull\n    private Enrollment enrollment;',
            'private Lesson lesson;': '@NotNull\n    private Lesson lesson;',
            'private BigDecimal watchedPercentage;': '@NotNull\n    @DecimalMin("0")\n    @DecimalMax("100")\n    private BigDecimal watchedPercentage;',
        }
    },
    'MomoPaymentRequest.java': {
        'imports': ['jakarta.validation.constraints.NotBlank', 'jakarta.validation.constraints.NotEmpty', 'jakarta.validation.constraints.NotNull', 'jakarta.validation.constraints.Positive'],
        'fields': {
            'private Integer userId;': '@NotNull\n    private Integer userId;',
            'private List<Integer> courseIds;': '@NotEmpty\n    private List<Integer> courseIds;',
            'private Long amount;': '@NotNull\n    @Positive\n    private Long amount;',
            'private String orderInfo;': '@NotBlank\n    private String orderInfo;',
        }
    },
}

for rel_path, data in annotations.items():
    if rel_path == 'MomoPaymentRequest.java':
        file = base / 'dto' / rel_path
    else:
        file = base / 'model' / rel_path
    text = file.read_text(encoding='utf-8')
    # ensure imports present
    for imp in data['imports']:
        if imp not in text:
            lines = text.splitlines(keepends=True)
            insert_at = 0
            for i, line in enumerate(lines):
                if line.startswith('import '):
                    insert_at = i + 1
            if insert_at == 0:
                for i, line in enumerate(lines):
                    if line.startswith('package '):
                        insert_at = i + 1
                        break
            lines.insert(insert_at, f'import {imp};\n')
            text = ''.join(lines)
    # add field constraints
    for orig, replacement in data['fields'].items():
        if orig in text and replacement not in text:
            text = text.replace(orig, replacement)
    file.write_text(text, encoding='utf-8')
    print('patched model', file)

print('done patching')
