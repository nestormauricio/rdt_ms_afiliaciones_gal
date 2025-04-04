package com.gal.afiliaciones.infrastructure.dao.repository.novelty;

import com.gal.afiliaciones.domain.model.novelty.PermanentNovelty;
import com.gal.afiliaciones.infrastructure.dto.novelty.ResponseConsultNoveltyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface PermanentNoveltyRepository extends JpaRepository<PermanentNovelty, Long>,
        JpaSpecificationExecutor<PermanentNovelty> {

    @Query(value = """
            select 
            na.id, 
            cr.nombre as channel, 
            to_char(na.fecha_recibido, 'YYYY-MM-DD') as registryDate, 
            na.tipo_documento_aportante as contributorIdentificationType, 
            na.numero_identificacion_aportante as contributorIdentification, 
            na.nombre_o_razon_social_aportante as nameOrCompanyName, 
            na.tipo_documento_cotizante as contributantIdentificationType, 
            na.numero_identificacion_cotizante as contributantIdentification, 
            na.primer_nombre_cotizante as contributantFirstName, 
            na.segundo_nombre_cotizante as contributantSecondName, 
            na.primer_apellido_cotizante as contributantSurname, 
            na.segundo_apellido_cotizante as contributantSecondSurname, 
            tn.descripcion as noveltyType, 
            en.estado as status, 
            cen.causal as causal 
            from novedad_afiliacion na 
            left join canal_radicacion cr on cr.id = na.canal 
            left join tipo_novedad tn  on tn.id = na.tipo_novedad 
            left join estado_novedad en on en.id = na.estado 
            left join causal_estado_novedad cen on cen.id = na.causal 
            where ((:documentType is null or na.tipo_documento_aportante = :documentType) or (:documentType is null or na.tipo_documento_cotizante = :documentType)) and 
            ((:documentNumber is null or na.numero_identificacion_aportante = :documentNumber) or (:documentNumber is null or na.numero_identificacion_cotizante = :documentNumber)) and 
            (:noveltyTypeId is null or na.tipo_novedad = :noveltyTypeId) and 
            (:statusId is null or na.estado = :statusId) and 
            (:startDateStr is null or (na.fecha_recibido >= to_timestamp(:startDateStr, 'YYYY-MM-DD HH24:MI:SS.FF'))) and 
            (:endDateStr is null or (na.fecha_recibido <= to_timestamp(:endDateStr, 'YYYY-MM-DD HH24:MI:SS.FF'))) and 
            (:channelId is null or na.canal = :channelId) """, nativeQuery = true)
    Page<ResponseConsultNoveltyDTO> findNoveltiesByFilters(String documentType, String documentNumber,
                                                           Long noveltyTypeId, Long statusId, String startDateStr,
                                                           String endDateStr, Long channelId, Pageable pageable);

}
