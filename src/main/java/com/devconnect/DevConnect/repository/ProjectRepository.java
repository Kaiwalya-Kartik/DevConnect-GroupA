package com.devconnect.DevConnect.repository;
import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> getProjectsBySkill(@Param("skillName") String skill);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m LEFT JOIN m.developer d WHERE p.owner.developerId = :id OR d.developerId = :id")
    List<Project> getProjectsByDeveloperId(@Param("id") Long id);
}
