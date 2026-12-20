package com.example.api.mapper;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.entity.BorrowRecord;
import com.example.api.vo.BorrowRecordVO;
import com.example.api.vo.HotBookVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 借阅记录表 Mapper（全部注解 SQL，无 XML）。
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

	/**
	 * 联表分页查询借阅记录（book + sys_user）。
	 * <ul>
	 *   <li>userId 非空时仅查该用户</li>
	 *   <li>status：BORROWED=在借未到期；OVERDUE=在借已逾期；RETURNED=已归还；null=全部</li>
	 *   <li>keyword 匹配 book.title / sys_user.username / book.isbn</li>
	 * </ul>
	 */
	@Select("""
			<script>
			SELECT r.id, r.user_id, u.username, r.book_id, b.title AS bookTitle, b.isbn AS bookIsbn,
			       r.borrow_date, r.due_date, r.return_date, r.status, r.renew_count, r.fine
			FROM borrow_record r
			JOIN book b ON b.id = r.book_id
			JOIN sys_user u ON u.id = r.user_id
			<where>
				<if test="userId != null">
					AND r.user_id = #{userId}
				</if>
				<if test="status != null">
					<choose>
						<when test="status == 'BORROWED'">
							AND r.status = 'BORROWED' AND r.due_date &gt;= #{now}
						</when>
						<when test="status == 'OVERDUE'">
							AND r.status = 'BORROWED' AND r.due_date &lt; #{now}
						</when>
						<when test="status == 'RETURNED'">
							AND r.status = 'RETURNED'
						</when>
					</choose>
				</if>
				<if test="keyword != null and keyword != ''">
					AND (b.title LIKE CONCAT('%', #{keyword}, '%')
						OR u.username LIKE CONCAT('%', #{keyword}, '%')
						OR b.isbn LIKE CONCAT('%', #{keyword}, '%'))
				</if>
			</where>
			ORDER BY r.borrow_date DESC, r.id DESC
			</script>
			""")
	IPage<BorrowRecordVO> selectBorrowPage(Page<BorrowRecordVO> page, @Param("userId") Long userId,
			@Param("status") String status, @Param("keyword") String keyword, @Param("now") LocalDateTime now);

	/** 按 id 查询借阅记录视图（联表 book + sys_user） */
	@Select("""
			SELECT r.id, r.user_id, u.username, r.book_id, b.title AS bookTitle, b.isbn AS bookIsbn,
			       r.borrow_date, r.due_date, r.return_date, r.status, r.renew_count, r.fine
			FROM borrow_record r
			JOIN book b ON b.id = r.book_id
			JOIN sys_user u ON u.id = r.user_id
			WHERE r.id = #{id}
			""")
	BorrowRecordVO selectBorrowVoById(@Param("id") Long id);

	/** 用户当前在借数量（库 status='BORROWED'，含已过期） */
	@Select("SELECT COUNT(*) FROM borrow_record WHERE user_id = #{userId} AND status = 'BORROWED'")
	long countActiveByUser(@Param("userId") Long userId);

	/** 用户是否存在逾期未还（status='BORROWED' AND due_date < now） */
	@Select("SELECT COUNT(*) FROM borrow_record WHERE user_id = #{userId} AND status = 'BORROWED' AND due_date < #{now}")
	long countOverdueByUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);

	/** 用户对某书是否存在未归还记录（含已过期） */
	@Select("SELECT COUNT(*) FROM borrow_record WHERE user_id = #{userId} AND book_id = #{bookId} AND status = 'BORROWED'")
	long countActiveByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

	/** 某书当前在借数量（库 status='BORROWED'，含已过期） */
	@Select("SELECT COUNT(*) FROM borrow_record WHERE book_id = #{bookId} AND status = 'BORROWED'")
	long countActiveByBook(@Param("bookId") Long bookId);

	/** 某书全部借阅记录数（在借 + 历史） */
	@Select("SELECT COUNT(*) FROM borrow_record WHERE book_id = #{bookId}")
	long countAllByBook(@Param("bookId") Long bookId);

	/** 全部在借记录数（含已过期） */
	@Select("SELECT COUNT(*) FROM borrow_record WHERE status = 'BORROWED'")
	long countAllActive();

	/** 全部逾期未还记录数 */
	@Select("SELECT COUNT(*) FROM borrow_record WHERE status = 'BORROWED' AND due_date < #{now}")
	long countAllOverdue(@Param("now") LocalDateTime now);

	/** 热门图书排行：按借阅次数降序取前 10，并列按 bookId ASC */
	@Select("""
			SELECT b.id AS bookId, b.title AS title, b.author AS author, COUNT(r.id) AS borrowCount
			FROM borrow_record r
			JOIN book b ON b.id = r.book_id
			GROUP BY b.id, b.title, b.author
			ORDER BY COUNT(r.id) DESC, b.id ASC
			LIMIT 10
			""")
	List<HotBookVO> selectHotBooks();

}
