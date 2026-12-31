
package com.repairflow.repairflow.config;

import com.repairflow.repairflow.entity.ServiceCategory;
import com.repairflow.repairflow.repository.ServiceCategoryRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CategoryDataInitializer implements CommandLineRunner {

    private final ServiceCategoryRepository categoryRepository;

    @Override
    public void run(String... args) {

        List<ServiceCategory> categories = List.of(

                createCategory("Plumbing",
                        "Pipe repair, tap installation, leakage and bathroom fittings"),

                createCategory("Electrical",
                        "Wiring, fans, lights, switches and electrical repairs"),

                createCategory("Carpentry",
                        "Furniture repair, doors, cupboards and woodwork"),

                createCategory("Painting",
                        "Interior painting, exterior painting and wall polishing"),

                createCategory("AC Repair",
                        "Air conditioner installation, servicing and repair"),

                createCategory("Appliance Repair",
                        "Refrigerator, washing machine and other appliance repairs"),

                createCategory("Cleaning",
                        "Home cleaning, bathroom cleaning and deep cleaning"),

                createCategory("Pest Control",
                        "Cockroach, termite, mosquito and other pest control"),

                createCategory("Welding",
                        "Metal fabrication, gate and grill welding"),

                createCategory("Masonry",
                        "Brickwork, plastering, tiles and wall repairs"),

                createCategory("Water Purifier Repair",
                        "RO installation, servicing and water purifier repair"),

                createCategory("Packers and Movers",
                        "House shifting, packing and furniture transportation")
        );

        for (ServiceCategory category : categories) {

            if (!categoryRepository.existsByNameIgnoreCase(
                    category.getName())) {

                categoryRepository.save(category);

                System.out.println(
                        "Category added: " + category.getName()
                );
            }
        }
    }

    private ServiceCategory createCategory(
            String name, String description) {

        ServiceCategory category = new ServiceCategory();

        category.setName(name);
        category.setDescription(description);
        category.setCategoryCode(
                "CAT-" + name.toUpperCase()
                        .replace(" ", "-")
        );
        category.setActive(true);

        return category;
    }
}
