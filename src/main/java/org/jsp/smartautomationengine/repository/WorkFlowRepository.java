package org.jsp.smartautomationengine.repository;

import jakarta.persistence.LockModeType;
import org.jsp.smartautomationengine.entity.WorkFlowModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkFlowRepository extends JpaRepository<WorkFlowModel, BigInteger> {

    public Optional<WorkFlowModel> findByWorkFlowCodeAndStatusFlag(String wf, String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM WorkFlowModel w WHERE w.workFlowCode=:code AND w.statusFlag=:status")
    WorkFlowModel findWithLock(@Param("code") String code,
                               @Param("status") String status);

    @Query(value = "SELECT MAX(work_Flow_Version) FROM workflow_model_master WHERE work_Flow_Code=:workFlowCode", nativeQuery = true)
    public BigInteger maxVersion(@Param("workFlowCode") String workFlowCode);

    WorkFlowModel findByWorkFlowIdAndTenantId(String workFlowId, String tenantId);

    List<WorkFlowModel> findByWorkFlowId(String workFlowId);
}
