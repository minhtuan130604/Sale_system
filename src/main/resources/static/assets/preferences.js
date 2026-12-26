// Set the page palette before the stylesheet and content load.
const shopPreferences = (() => {
    const root = document.documentElement;
    const read = key => { try { return localStorage.getItem('lp.' + key); } catch { return null; } };
    const save = (key, value) => { try { localStorage.setItem('lp.' + key, value); } catch {} };
    const system = matchMedia('(prefers-color-scheme: dark)');
    let theme = read('theme');
    const applyTheme = () => {
        root.dataset.theme = theme || (system.matches ? 'dark' : 'light');
        document.querySelector('#theme')?.setAttribute('aria-pressed',String(root.dataset.theme === 'dark'));
    };
    applyTheme();
    system.addEventListener('change', applyTheme);
    root.lang = read('language') === 'vi' ? 'vi' : 'ru';
    const words = new Map(`
Язык|Ngôn ngữ
Тёмная тема|Chế độ tối
Тёмная|Tối
Светлая|Sáng
Самовывоз|Nhận tại cửa hàng
Мобильная техника|Thiết bị di động
Компьютеры|Máy tính và thiết bị
Звук и игры|Âm thanh và giải trí
Смартфоны|Điện thoại
Ноутбуки|Laptop
Планшеты|Máy tính bảng
Наушники|Tai nghe
Смарт-часы|Đồng hồ thông minh
Колонки|Loa
Мониторы|Màn hình
Гейминг|Gaming
Геймпад Axis S|Tay cầm Axis S
Геймпад Axis Pro|Tay cầm Axis Pro
Консоль Play Go|Máy chơi game Play Go
Экшн-камера Trek 4K|Camera hành trình Trek 4K
Зарядное устройство Volt|Củ sạc Volt
Внешний аккумулятор Power|Pin dự phòng Power
USB-хаб Link|Hub USB Link
Камеры|Máy ảnh
Клавиатуры|Bàn phím
Мыши|Chuột
Аксессуары|Phụ kiện
+ Новый товар|+ Thêm sản phẩm
/ Каталог|/ Danh mục
Apple / Смартфоны|Apple / Điện thoại
L&P — главная|L&P — Trang chủ
L&P / Электроника|L&P / Điện tử
L&P / О проекте|L&P / Giới thiệu
Администратор|Quản trị viên
Аккаунт создан. Войдите в магазин.|Đã tạo tài khoản. Hãy đăng nhập.
В каталог →|Xem sản phẩm →
В корзине пока пусто|Giỏ hàng đang trống
В корзину|Thêm vào giỏ
В корзину →|Xem giỏ →
В магазин|Về cửa hàng
В обработке|Đang xử lý
В центре внимания|Sản phẩm nổi bật
В этом месяце ещё нет завершённых продаж.|Tháng này chưa có đơn hoàn tất.
Ваш вопрос|Câu hỏi của bạn
Ваш заказ|Đơn hàng của bạn
Вернуться в магазин|Về cửa hàng
Весь каталог →|Xem tất cả →
Войти|Đăng nhập
Войти для покупки|Đăng nhập để mua
Войти и написать отзыв|Đăng nhập để đánh giá
Войти и сохранить|Đăng nhập để lưu
Все категории|Tất cả danh mục
Все статусы|Tất cả trạng thái
Все товары →|Tất cả sản phẩm →
Все →|Tất cả →
Вход в аккаунт|Đăng nhập
Вход в магазин|Đăng nhập
Выберите категорию|Chọn danh mục
Выйти|Đăng xuất
Выручка за месяц|Doanh thu tháng
Главная|Trang chủ
Далее|Tiếp
Демо · Вход без ввода пароля|Dùng thử · Đăng nhập nhanh
До|Đến
Дождитесь подтверждения в разделе «Заказы».|Chờ xác nhận trong mục Đơn hàng.
Есть вопрос?|Bạn cần hỗ trợ?
За всё время|Từ trước đến nay
Завершено заказов|Đơn hoàn tất
Завершены|Đã hoàn tất
Заказ|Đơn hàng
Заказ оформлен. Статус можно проверить на этой странице.|Đã đặt hàng. Bạn có thể theo dõi trạng thái tại đây.
Заказов пока нет|Bạn chưa có đơn hàng
Заказы|Đơn hàng
Заказы не найдены|Không tìm thấy đơn hàng
Заказы →|Đơn hàng →
Закрыть|Đóng
Зарегистрироваться|Đăng ký
Здесь появятся первые заказы магазина.|Đơn hàng đầu tiên sẽ xuất hiện tại đây.
Избранное|Yêu thích
Избранное →|Yêu thích →
Изменения сохранены|Đã lưu thay đổi
Изменить|Sửa
Изображение · JPEG или PNG|Hình ảnh · JPEG hoặc PNG
Имя|Họ tên
Имя или почта|Tên hoặc email
Итого|Tổng cộng
Карточка товара|Thông tin sản phẩm
Каталог|Danh mục
Категория|Danh mục
Количество|Số lượng
Корзина|Giỏ hàng
Лидеры продаж|Bán chạy
Логин|Tên đăng nhập
Магазин работает на Java 21, Spring Boot, Thymeleaf и PostgreSQL.|Cửa hàng sử dụng Java 21, Spring Boot, Thymeleaf và PostgreSQL.
Магазин электроники|Cửa hàng điện tử
Максимальная цена|Giá tối đa
Месяц|Tháng
Минимальная цена|Giá tối thiểu
Мои заказы|Đơn hàng của tôi
Мой аккаунт|Tài khoản của tôi
На главную →|Về trang chủ →
Нажмите на сердце рядом с товаром, чтобы сохранить его здесь.|Nhấn biểu tượng trái tim để lưu sản phẩm vào đây.
Назад|Trước
Название|Tên sản phẩm
Найти|Tìm
Написать в поддержку →|Liên hệ hỗ trợ →
Не менее 8 символов|Ít nhất 8 ký tự
Неверный логин или пароль|Sai tên đăng nhập hoặc mật khẩu
Ничего не найдено|Không tìm thấy sản phẩm
Новый аккаунт|Tài khoản mới
Новый пароль, если хотите его сменить|Mật khẩu mới nếu muốn thay đổi
Новый статус|Trạng thái mới
Номер заказа или имя|Mã đơn hoặc tên
О проекте|Giới thiệu
Обзор|Tổng quan
Обзор магазина|Tổng quan cửa hàng
Обновить|Cập nhật
Обращений пока нет.|Chưa có yêu cầu hỗ trợ.
Ожидают подтверждения|Chờ xác nhận
Описание|Mô tả
Оплата при получении|Thanh toán khi nhận hàng
Оставить отзыв|Gửi đánh giá
От|Từ
Отзывы|Đánh giá
Открыть каталог →|Xem sản phẩm →
Отменены|Đã hủy
Отметить решённым|Đánh dấu đã giải quyết
Отправить|Gửi
Отправлены|Đã gửi
Оформите заказ без предоплаты.|Đặt hàng không cần trả trước.
Оформить заказ|Đặt hàng
Оценка|Điểm đánh giá
Ошибка|Lỗi
Пароль|Mật khẩu
Перейти в каталог →|Xem sản phẩm →
По умолчанию|Mặc định
Поддержка|Hỗ trợ
Поддержка →|Hỗ trợ →
Подробнее|Xem chi tiết
Поиск|Tìm kiếm
Поиск заказов|Tìm đơn hàng
Поиск по магазину|Tìm sản phẩm
Поиск товаров|Tìm sản phẩm
Показать|Xem
Покупатели|Khách hàng
Покупатель|Khách hàng
Пользователи|Người dùng
Пользователь|Người dùng
После входа вы вернётесь к покупкам.|Bạn sẽ quay lại mua sắm sau khi đăng nhập.
Последние заказы|Đơn gần đây
Применить|Áp dụng
Проверьте данные|Kiểm tra lại thông tin
Продано товаров|Sản phẩm đã bán
Проект на GitHub →|Mã nguồn trên GitHub →
Профиль|Tài khoản
Расскажите о товаре|Chia sẻ cảm nhận về sản phẩm
Роль|Vai trò
Самовывоз после подтверждения|Nhận tại cửa hàng sau khi xác nhận
Сбросить|Đặt lại
Сбросить фильтры|Xóa bộ lọc
Смотреть каталог|Xem danh mục
Сначала дешевле|Giá tăng dần
Сначала дороже|Giá giảm dần
Создать аккаунт|Tạo tài khoản
Сортировка|Sắp xếp
Сохранить|Lưu
Статус|Trạng thái
Телефон|Số điện thoại
Товар|Sản phẩm
Товары|Sản phẩm
Товары не найдены|Không tìm thấy sản phẩm
У этого товара пока нет отзывов.|Sản phẩm này chưa có đánh giá.
Увеличить|Tăng
Удалить|Xóa
Удалить пользователя?|Xóa người dùng?
Удалить товар?|Xóa sản phẩm?
Уже есть аккаунт? Войти|Đã có tài khoản? Đăng nhập
Уменьшить|Giảm
Управление|Quản trị
Учебный проект Ха Фам Минь Туана. Первую версию я написал на втором курсе Финансового университета при Правительстве Российской Федерации.|Dự án của Hà Phạm Minh Tuân, bắt đầu từ năm hai tại Đại học Tài chính trực thuộc Chính phủ Liên bang Nga.
Фильтры|Bộ lọc
Цена, ₽|Giá, ₽
Электронная почта|Email
за шт.|mỗi sản phẩm
← Мои заказы|← Đơn hàng của tôi
← Продолжить покупки|← Tiếp tục mua sắm
Открыто|Đang mở
Решено|Đã giải quyết
При получении|Khi nhận hàng
Ожидает подтверждения|Chờ xác nhận
Отправлен|Đã gửi
Завершён|Đã hoàn tất
Отменён|Đã hủy
Страница не найдена|Không tìm thấy trang
Запрос не выполнен|Yêu cầu chưa được xử lý
Недостаточно прав или истекло время сеанса.|Không có quyền hoặc phiên đã hết hạn.
Обновите страницу и проверьте данные.|Hãy tải lại trang và kiểm tra thông tin.
Проверьте поля. Возможно, логин или почта уже заняты.|Vui lòng kiểm tra thông tin. Tên đăng nhập hoặc email có thể đã được dùng.
Изменения не сохранены. Проверьте поля и связанные записи.|Chưa lưu thay đổi. Hãy kiểm tra thông tin và dữ liệu liên quan.
Максимальная цена должна быть не ниже минимальной|Giá tối đa phải lớn hơn hoặc bằng giá tối thiểu
Товар добавлен|Đã thêm vào giỏ
Добавлено в избранное|Đã lưu vào yêu thích
Удалено из избранного|Đã xóa khỏi yêu thích
Не удалось обновить. Проверьте соединение.|Chưa thể cập nhật. Hãy kiểm tra kết nối.
Не более 99 шт.|Tối đa 99 sản phẩm.
Корзина пуста|Giỏ hàng trống
Состав или цена изменились. Проверьте корзину ещё раз.|Sản phẩm hoặc giá đã thay đổi. Hãy kiểm tra lại giỏ hàng.
Сумма изменилась. Проверьте корзину ещё раз.|Tổng tiền đã thay đổi. Hãy kiểm tra lại giỏ hàng.
Товар недоступен|Sản phẩm không khả dụng
Цена недоступна|Chưa có giá
Товар уже удалён|Sản phẩm đã bị xóa
`.trim().split('\n').map(line => line.split('|')));
    const units = new Map([
        ['ГБ','GB'], ['ТБ','TB'], ['мм','mm'], ['Вт','W'], ['Гц','Hz'], ['Мп','MP'], ['мА·ч','mAh'],
        ['Чёрный','Đen'], ['Белый','Trắng'], ['Титан','Titan'], ['Серый','Xám'], ['Серебристый','Bạc'],
        ['Голубой','Xanh nhạt'], ['Синий','Xanh lam'], ['Серебро','Bạc'], ['Лаванда','Tím nhạt'],
        ['Золото','Vàng'], ['Графит','Than chì'], ['Шумоподавление','Chống ồn'], ['Кремовый','Kem'],
        ['Внутриканальные','Nhét tai'], ['До 24 ч с кейсом','Tối đa 24 giờ với hộp sạc'],
        ['Розовый','Hồng'], ['Оранжевый','Cam'], ['До 8 ч','Tối đa 8 giờ'], ['Красный','Đỏ'],
        ['Вибрация','Phản hồi rung'], ['Беззеркальная','Không gương lật'], ['Компактная','Nhỏ gọn'],
        ['кадр/с','fps'], ['Стабилизация','Chống rung'], ['Механическая','Phím cơ'],
        ['Полноразмерная','Cỡ đầy đủ'], ['Подсветка RGB','Đèn RGB'], ['Беспроводная','Không dây'],
        ['Эргономичная','Công thái học'], ['Игровая','Chơi game'], [' ч',' giờ']
    ]);
    function spec(value) {
        if (root.lang === 'vi') for (const [ru, vi] of units) value = value.replaceAll(ru, vi);
        return value;
    }
    function text(value) {
        if (root.lang !== 'vi') return value;
        const key = value.trim().replace(/\s+/g,' ');
        const vi = words.get(key) ?? key.replace(/^Заказ № /,'Đơn hàng #')
            .replace(/^Артикул LP-/,'Mã LP-').replace(/^Отзывы \(/,'Đánh giá (')
            .replace(/^Поиск · /,'Tìm kiếm · ').replace(/ и другие$/,' và sản phẩm khác')
            .replace(/^(\d+) шт\.$/,'$1 sản phẩm');
        return key === vi ? value : value.replace(value.trim(),vi);
    }
    const original = new WeakMap();
    function translate() {
        const walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT);
        while (walker.nextNode()) {
            const node = walker.currentNode;
            if (node.parentElement.closest('script,style,textarea,[translate=no],#language,svg')) continue;
            if (!original.has(node)) original.set(node,node.data);
            const ru = original.get(node);
            if (/[а-яё]/i.test(ru)) node.data = node.parentElement.hasAttribute('data-spec') ? spec(ru) : text(ru);
        }
        for (const attr of ['aria-label','placeholder','data-confirm']) {
            for (const el of document.querySelectorAll('[' + attr + ']')) {
                const key = 'ru' + attr.replaceAll('-', '');
                el.dataset[key] ??= el.getAttribute(attr);
                el.setAttribute(attr,text(el.dataset[key]));
            }
        }
        document.title = text(title.split(' · ')[0]) + ' · L&P';
    }
    const title = document.title;
    document.addEventListener('DOMContentLoaded', () => {
        applyTheme();
        const language = document.getElementById('language');
        if (!language) return;
        language.value = root.lang;
        translate();
        language.onchange = () => {
            root.lang = language.value;
            save('language',root.lang);
            translate();
        };
        document.querySelector('#theme').onclick = () => {
            theme = root.dataset.theme === 'dark' ? 'light' : 'dark';
            save('theme',theme);
            applyTheme();
        };
    });
    return {text};
})();
