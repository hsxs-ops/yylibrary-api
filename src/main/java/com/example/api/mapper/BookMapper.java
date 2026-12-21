package com.example.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.api.entity.Book;
import com.example.api.vo.BookVO;
import com.example.api.vo.StatsOverviewVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 图书表 Mapper（全部注解 SQL，无 XML）。
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {

	/** 条件扣减库存：仅当 available_stock > 0 时成功（返回 1），否则返回 0 */
	@Update("UPDATE book SET available_stock = available_stock - 1 WHERE id = #{id} AND available_stock > 0")
	int deductStock(Long id);

	/** 条件归还库存：不超过总库存 */
	@Update("UPDATE book SET available_stock = available_stock + 1 WHERE id = #{id} AND available_stock < total_stock")
	int restoreStock(Long id);

	/** 总览聚合：图书种数（含下架）/ 总册 / 可借册 */
	@Select("SELECT COUNT(*) AS bookTitleCount, COALESCE(SUM(total_stock), 0) AS totalStock, "
			+ "COALESCE(SUM(available_stock), 0) AS availableStock FROM book")
	StatsOverviewVO selectStockOverview();

	/** 联表分页查询图书（含分类名）；status 为 null 时不过滤上下架 */
	@Select("""
			<script>
			SELECT b.id, b.isbn, b.title, b.author, b.publisher, b.publish_date, b.category_id,
			       c.name AS categoryName, b.cover_url, b.price, b.location, b.summary,
			       b.total_stock, b.available_stock, b.status, b.create_time,
			       EXISTS(SELECT 1 FROM ebook e WHERE e.book_id = b.id AND e.status = 1) AS hasEbook
			FROM book b
			LEFT JOIN book_category c ON c.id = b.category_id
			<where>
				<if test="keyword != null and keyword != ''">
					AND (b.title LIKE CONCAT('%', #{keyword}, '%')
						OR b.author LIKE CONCAT('%', #{keyword}, '%')
						OR b.isbn LIKE CONCAT('%', #{keyword}, '%'))
				</if>
				<if test="categoryId != null">
					AND b.category_id = #{categoryId}
				</if>
				<if test="status != null">
					AND b.status = #{status}
				</if>
			</where>
			ORDER BY b.id ASC
			</script>
			""")
	IPage<BookVO> selectBookPage(Page<BookVO> page, @Param("keyword") String keyword,
			@Param("categoryId") Long categoryId, @Param("status") Integer status);

	/** 按 id 查询图书详情（含分类名，不区分上下架） */
	@Select("""
			SELECT b.id, b.isbn, b.title, b.author, b.publisher, b.publish_date, b.category_id,
			       c.name AS categoryName, b.cover_url, b.price, b.location, b.summary,
			       b.total_stock, b.available_stock, b.status, b.create_time,
			       EXISTS(SELECT 1 FROM ebook e WHERE e.book_id = b.id AND e.status = 1) AS hasEbook
			FROM book b
			LEFT JOIN book_category c ON c.id = b.category_id
			WHERE b.id = #{id}
			""")
	BookVO selectBookVoById(@Param("id") Long id);

}
