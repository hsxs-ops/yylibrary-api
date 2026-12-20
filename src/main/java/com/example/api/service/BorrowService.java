package com.example.api.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.api.dto.BorrowDTO;
import com.example.api.vo.BorrowRecordVO;

/**
 * 借阅服务：借书 / 我的借阅 / 续借 / 还书 / 管理端借阅查询与代办归还。
 */
public interface BorrowService {

	BorrowRecordVO borrow(BorrowDTO dto);

	IPage<BorrowRecordVO> pageMy(String status, int page, int size);

	BorrowRecordVO renew(Long id);

	BorrowRecordVO returnBook(Long id);

	IPage<BorrowRecordVO> pageAdmin(String status, String keyword, int page, int size);

	BorrowRecordVO adminReturn(Long id);

}
