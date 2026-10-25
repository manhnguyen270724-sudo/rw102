package utils.generic;

/**
 * Functional Interface chuyển đổi một mảng cột từ dòng CSV thành đối tượng kiểu T.
 *
 * @param <T> Kiểu đối tượng đầu ra
 */
@FunctionalInterface
public interface ICsvRowParser<T> {

    /**
     * Parse mảng các cột của một dòng CSV thành đối tượng T.
     *
     * @param columns    mảng các giá trị cột đã bóc tách từ file CSV
     * @param lineNumber số thứ tự dòng trong file (dùng để báo lỗi chi tiết)
     * @return đối tượng entity kiểu T
     * @throws Exception nếu dòng thiếu cột hoặc sai định dạng cơ bản
     */
    T parse(String[] columns, int lineNumber) throws Exception;
}
