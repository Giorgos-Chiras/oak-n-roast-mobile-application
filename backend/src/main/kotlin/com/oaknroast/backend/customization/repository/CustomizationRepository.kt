package com.oaknroast.backend.customization.repository

import com.oaknroast.backend.customization.enums.CustomizationType
import com.oaknroast.backend.customization.model.Customization
import com.oaknroast.backend.menu.enums.MenuItemCategory
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface CustomizationRepository : JpaRepository<Customization,Long> {
    fun findCustomizationById(id: Long): Optional<Customization>
    fun findCustomizationsByType(type: CustomizationType): List<Customization>
}