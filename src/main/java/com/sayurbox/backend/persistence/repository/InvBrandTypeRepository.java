package com.sayurbox.backend.persistence.repository;

import com.sayurbox.backend.persistence.domain.InvBrandType;
import com.sayurbox.backend.persistence.projection.Brand;
import com.sayurbox.backend.persistence.projection.BrandColor;
import com.sayurbox.backend.persistence.projection.BrandSize;
import com.sayurbox.backend.persistence.projection.BrandType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvBrandTypeRepository extends JpaRepository<InvBrandType, Long>, JpaSpecificationExecutor<InvBrandType> {
    InvBrandType findByBrandCodeAndTypeCodeAndColorCodeAndSizeCode(String brandCode,String typeCode,String colorCode,String sizeCode);
    List<BrandType> findDistinctByBrandCodeOrderByTypeNameAsc(String brandCode);
    List<BrandColor> findDistinctByBrandCodeAndTypeCodeOrderByColorAsc(String brandCode, String typeCode);
    List<BrandSize> findDistinctByBrandCodeAndTypeCodeAndColorCodeOrderBySizeAsc(String brandCode, String typeCode, String colorCode);
    @Query(value = "SELECT distinct(brand_name) as brandName, brand_code  as brandCode, storage_type as storageType\n" +
            "FROM inv_brand_type where storage_type = :storageType \n" +
            "order by brand_name asc;", nativeQuery = true)
    List<Brand> findDistinctBrandName(@Param("storageType")String storageType);

    List<BrandType> findDistinctByStorageType(String storageType);

    InvBrandType findByTypeCodeAndStorageType(String typeCode, String storageType);
}



