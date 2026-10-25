package backend.repository;

import java.sql.SQLException;
import java.util.List;

/**
 * Interface Generic cho Repository hỗ trợ thao tác lưu dữ liệu hàng loạt (Batch Insert).
 *
 * @param <T> Kiểu Entity
 */
public interface IGenericImportRepository<T> {

    /**
     * Import danh sách đối tượng T vào Database theo batch trong transaction.
     *
     * @param entities danh sách entity cần import
     * @return mảng kết quả số bản ghi bị ảnh hưởng
     * @throws SQLException nếu có lỗi SQL
     */
    int[] importBatch(List<T> entities) throws SQLException;
}
