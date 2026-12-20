package com.example.api.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.api.entity.BookCategory;
import com.example.api.vo.CategoryStatsVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 图书分类表 Mapper（全部注解 SQL，无 XML）。
 */
@Mapper
public interface BookCategoryMapper extends BaseMapper<BookCategory> {

	/** 分类统计：返回全部分类（无图书计 0），按 sort ASC, id ASC */
	@Select("""
			SELECT c.id AS categoryId,
			       c.name AS categoryName,
			       COUNT(b.id) AS bookCount,
			       COALESCE(SUM(b.total_stock), 0) AS totalStock
			FROM book_category c
			LEFT JOIN book b ON b.category_id = c.id
			GROUP BY c.id, c.name, c.sort
			ORDER BY c.sort ASC, c.id ASC
			""")
	List<CategoryStatsVO> selectCategoryStats();

}
