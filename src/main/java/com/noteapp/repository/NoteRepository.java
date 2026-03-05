package com.noteapp.repository;

import com.noteapp.entity.Note;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    // get all notes in a notebook for a specific user
    List<Note> findByNotebookIdAndNotebookUserId(Long notebookId, Long userId);


    // get paginated notes in a notebook for a specific user
    Page<Note> findByNotebookIdAndNotebookUserId(Long notebookId, Long userId, Pageable pageable);

    // search notes by title or content for a specific user
    @Query("""
                SELECT n
                FROM Note n
                WHERE (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
                AND n.notebook.user.id = :userId
            """)
    List<Note> searchByKeywordAndUserId(@Param("keyword") String keyword, @Param("userId") Long userId);

    // find notes by tag name (no user specific filtering here)
    List<Note> findByTagsName(String tagName);

    // find all notes for a specific user (no notebook filtering)
    List<Note> findByNotebookUserId(Long userId);

    // find all notes sorted by last edited for a specific user
    @Query("""
                SELECT n
                FROM Note n
                WHERE n.notebook.user.id = :userId
                ORDER BY n.lastEdited DESC
            """)
    List<Note> findByNotebookUserIdOrderByLastEditedDesc(@Param("userId") Long userId);

    // count all notes for a specific user
    @Query("SELECT COUNT(n) FROM Note n WHERE n.notebook.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    // calculate average note content length for a specific user
    @Query("SELECT AVG(LENGTH(n.content)) FROM Note n WHERE n.notebook.user.id = :userId")
    Double averageContentLengthByUserId(@Param("userId") Long userId);

    // find longest notes for a specific user (with pagination)
    @Query("""
                SELECT n
                FROM Note n
                WHERE n.notebook.user.id = :userId
                ORDER BY LENGTH(n.content) DESC
            """)
    Page<Note> findLongestNotesByUserId(Pageable pageable, @Param("userId") Long userId);

    // group by notebook for a specific user
    @Query("""
                SELECT n.notebook.name, COUNT(n)
                FROM Note n
                WHERE n.notebook.user.id = :userId
                GROUP BY n.notebook.name
            """)
    List<Object[]> countNotesByNotebookAndUserId(@Param("userId") Long userId);

    @Query("""
                SELECT n
                FROM Note n
                WHERE n.notebook.id = :notebookId AND n.notebook.user.id = :userId
                ORDER BY n.lastEdited DESC
            """)
    List<Note> findByNotebookIdOrderByLastEditedDesc(@Param("notebookId") Long notebookId);

    // search notes by title or content for a specific user (paginated)
    @Query("""
                SELECT n
                FROM Note n
                WHERE (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
                  AND n.notebook.user.id = :userId
            """)
    Page<Note> searchByKeywordAndUserId(@Param("keyword") String keyword,
                                        @Param("userId") Long userId,
                                        Pageable pageable);

}
