package utils.generic;

import java.util.List;

/**
 * Functional Interface thực hiện lưu hàng loạt (Batch Insert) trong Transaction cho danh sách Entity T.
 *
 * @param <T> Kiểu Entity
 */
@FunctionalInterface
public interface IBatchSaver<T> {

    /**
     * Thực hiện import danh sách đối tượng T vào CSDL bằng Batch & Transaction.
     *
     * @param entities danh sách các đối tượng hợp lệ cần lưu
     * @return mảng kết quả số bản ghi bị ảnh hưởng
     * @throws Exception nếu xảy ra lỗi trong quá trình thực thi Transaction
     */
    int[] saveBatch(List<T> entities) throws Exception;
}
