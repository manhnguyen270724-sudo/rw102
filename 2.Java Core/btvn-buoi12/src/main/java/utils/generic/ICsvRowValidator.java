package utils.generic;

import java.util.List;

/**
 * Functional Interface kiểm tra tính hợp lệ và nghiệp vụ của đối tượng kiểu T.
 *
 * @param <T> Kiểu đối tượng cần kiểm tra
 */
@FunctionalInterface
public interface ICsvRowValidator<T> {

    /**
     * Kiểm tra tính hợp lệ của đối tượng T (bao gồm kiểm tra logic, trùng lặp, tồn tại trong DB,...).
     *
     * @param entity     đối tượng entity đã được parse
     * @param columns    mảng cột gốc từ file CSV
     * @param lineNumber số thứ tự dòng trong file
     * @return danh sách các câu thông báo lỗi; trả về danh sách rỗng nếu dòng hợp lệ
     * @throws Exception nếu có lỗi phát sinh trong quá trình kiểm tra (ví dụ lỗi kết nối CSDL)
     */
    List<String> validate(T entity, String[] columns, int lineNumber) throws Exception;
}
