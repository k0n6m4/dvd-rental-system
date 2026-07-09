package com.mycompany.sysdev;

import java.io.IOException;
import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;


public class Menu {
    private static Scanner scanner = new Scanner(System.in);
    private static Goods goods = new Goods();
    private static MemberManager memberManager = new MemberManager(); 

    public static void main(String[] args) {
        System.out.println("商品情報を読み込んでいます...");
        goods.loadGoodsFromCSV(); // 商品情報の読み込み
        System.out.println("読み込み完了。登録されている商品数: " + goods.getGoodsList().size());
        mainMenu();
    }

    public static void mainMenu() {
        while (true) {
            
            System.out.println("商品情報を読み込んでいます...");
            goods.loadGoodsFromCSV(); // 商品情報の読み込み
            System.out.println("読み込み完了。登録されている商品数: " + goods.getGoodsList().size());   
            
            System.out.println("***** スタッフメインメニュー *****");
            System.out.println("1: レンタルメニュー");
            System.out.println("2: 会員情報管理メニュー");
            System.out.println("3: 商品情報管理メニュー");
            System.out.println("0: 終了");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            switch (choice) {
                case 1:
                    rentalMenu();
                    break;
                case 2:
                    //System.out.println("会員情報管理メニューは未実装です。");  
                    memberManagementMenu(); // 会員情報管理メニューへ
                    break;
                case 3:
                    goods.goodsManageMenu(scanner); // 商品情報管理メニューへ
                    break;
                case 0:
                    if (confirmExit()) {
                        System.out.println("プログラムを終了します。");
                        return;
                    } else {
                        System.out.println("メインメニューに戻ります。");
                    }
                    break;
                default:
                    System.out.println("無効な入力です。再度入力してください。");
            }
        }
    }
    
    private static void rentalMenu() {
        while (true) {
            System.out.println("***** レンタルメニュー *****");
            System.out.println("1: 貸出");
            System.out.println("2: 返却");
            System.out.println("0: スタッフメインメニューに戻る");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            switch (choice) {
                case 1:
                    Lend.lendMenu();
                    break;
                case 2:
                    Ret.retMenu();
                    break;
                case 0:
                    return; // メインメニューに戻る
                default:
                    System.out.println("無効な入力です。再度入力してください。");
            }
        }   
    }
    /*
     * 関数名            : memberManagementMenu
     * 機能              : 【D-1120】会員情報管理メニューを表示し、ユーザーの選択に基づき会員の登録、変更、削除の処理を行う
     * 入力パラメータ    : なし
     * 出力パラメータ    : なし
     * 戻り値            : void
     * 特記事項          : 
     *                      - ユーザーが入力した選択肢に応じて、registerMemberFlow または modifyOrDeleteMemberFlow を呼び出す。
     *                      - 無効な入力があった場合、再度入力を促す。
     *                      - "0"を選択すると、スタッフメインメニューに戻る。
     */
    private static void memberManagementMenu() {
        while (true) {
            System.out.println("*****会員情報管理メニュー*****");
            System.out.println("1: 新規会員登録画面");
            System.out.println("2: 会員一覧画面");
            System.out.println("3: 会員変更画面");
            System.out.println("4: 会員削除画面");
            System.out.println("0: スタッフメインメニューに戻る");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            switch (choice) {
                case 1:
                    registerMemberFlow();
                    break;
                case 2:
                    memberListFlow();
                    break;
                case 3:
                    modifyMemberFlow();
                    break;
                case 4:
                    deleteMemberFlow();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("無効な入力です。再度入力してください。");
            }
        }
    }
    /*
     * 関数名            : registerMemberFlow
     * 機能              : 【D-1122】新規会員登録のためのフローを管理し、ユーザーの入力に基づいて会員情報の入力および確認を行う
     * 入力パラメータ    : なし
     * 出力パラメータ    : なし
     * 戻り値            : void
     * 特記事項          : 
     *                      - ユーザーが情報入力を選択した場合、inputNewMember メソッドを呼び出して新規会員情報を取得する。
     *                      - 新規会員情報が正しく入力された場合、confirmAndRegisterMember メソッドを通じて会員を登録する。
     *                      - "0"を選択すると、会員情報管理メニューに戻る。
     */
    private static void registerMemberFlow() {
        Member newMember = inputNewMember();
        if (newMember != null) {
            confirmAndRegisterMember(newMember);
        }
    }
    /*
     * 関数名            : inputNewMember
     * 機能              : 【D-1122】ユーザーから新規会員情報を入力として受け取り、Member オブジェクトを生成する
     * 入力パラメータ    : なし
     * 出力パラメータ    : なし
     * 戻り値            : Member : 入力された情報に基づいて生成された新規会員オブジェクト
     * 特記事項          : 
     *                      - ユーザーから名前、住所、電話番号、生年月日を順に入力として受け取る。
     *                      - 生年月日は "yyyyMMdd" 形式でフォーマットされる。
     *                      - 会員IDは "99" + 現在の日付（"yyyyMMdd"） + 当日の会員数に基づく2桁の連番で生成される。
     *                      - 入力された電話番号や生年月日に対するバリデーションは行われていないため、必要に応じて追加すること。
     */   
    private static Member inputNewMember() {
        System.out.println("*****新規会員登録*****");
        System.out.println("（0を入力すると中断します）");

        System.out.print("氏名＞ ");
        String name = scanner.nextLine().trim();
        if (name.equals("0")) {
            System.out.println("登録を中断しました。");
            return null;
        }
        if (name.isEmpty()) {
            System.out.println("氏名を入力してください。");
            return null;
        }

        System.out.print("住所＞ ");
        String address = scanner.nextLine().trim();
        if (address.equals("0")) {
            System.out.println("登録を中断しました。");
            return null;
        }
        if (address.isEmpty()) {
            System.out.println("住所を入力してください。");
            return null;
        }

        System.out.print("電話番号（000-0000-0000形式）＞ ");
        String phone = scanner.nextLine().trim();
        if (phone.equals("0")) {
            System.out.println("登録を中断しました。");
            return null;
        }
        if (!phone.matches("\\d{3}-\\d{4}-\\d{4}")) {
            System.out.println("電話番号の形式が正しくありません。");
            return null;
        }

        System.out.println("生年月日");
        System.out.print("年（西暦）＞ ");
        String year = scanner.nextLine().trim();
        if (year.equals("0")) {
            System.out.println("登録を中断しました。");
            return null;
        }
        System.out.print("月＞ ");
        String month = scanner.nextLine().trim();
        if (month.equals("0")) {
            System.out.println("登録を中断しました。");
            return null;
        }
        System.out.print("日＞ ");
        String day = scanner.nextLine().trim();
        if (day.equals("0")) {
            System.out.println("登録を中断しました。");
            return null;
        }

        if (!Common.isValidDate(year, month, day)) {
            System.out.println("無効な日付です。");
            return null;
        }
        String birthDate = year + String.format("%02d", Integer.parseInt(month))
                         + String.format("%02d", Integer.parseInt(day));

        return new Member("", name, address, phone, birthDate);
    }
    /*
     * 関数名            : confirmAndRegisterMember
     * 機能              : 【D-1123】入力された新規会員情報を確認し、ユーザーの承認に基づいて会員を登録する
     * 入力パラメータ    : 
     *                      Member member : 登録を確認および実行する対象の会員オブジェクト
     * 出力パラメータ    : なし
     * 戻り値            : void
     * 特記事項          : 
     *                      - ユーザーが会員情報の登録を承認した場合、MemberManager の addMember メソッドを呼び出して会員を登録する。
     *                      - 登録後、スタッフメインメニューに戻る。
     *                      - ユーザーがキャンセルを選択した場合、登録フローを中断し、新規会員情報入力画面に戻る。
     *                      - 会員情報の保存中に IOException が発生した場合、エラーメッセージを表示する。
     */
    private static void confirmAndRegisterMember(Member member) {
        while (true) {
            System.out.println("*****新規会員登録確認*****");
            System.out.println("氏名: " + member.getName());
            System.out.println("住所: " + member.getAddress());
            System.out.println("電話番号: " + member.getPhone());
            System.out.println("生年月日: " + formatBirthDate(member.getBirthDate()));
            System.out.println("1: 登録");
            System.out.println("0: 会員情報管理メニューに戻る");
            System.out.println("2: 新規会員登録画面に戻る");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            if (choice == 1) {
                String memberId = memberManager.addMember(member);
                if (memberId != null) {
                    System.out.println("会員登録が完了しました。会員ID: " + memberId);
                } else {
                    System.out.println("会員登録に失敗しました。");
                }
                return;
            } else if (choice == 0) {
                return;
            } else if (choice == 2) {
                registerMemberFlow();
                return;
            } else {
                System.out.println("無効な入力です。再度入力してください。");
            }
        }
    }
    /*
     * 関数名            : memberListFlow
     * 機能              : 【D-1121】会員一覧画面を表示する
     *                     氏名またはIDで検索することもできる
     */
    private static void memberListFlow() {
        try {
            memberManager.loadMembers();
        } catch (IOException e) {
            System.out.println("会員情報の読み込みに失敗しました: " + e.getMessage());
            return;
        }

        List<Member> members = memberManager.getMembers();
        if (members.isEmpty()) {
            System.out.println("登録されている会員がありません。");
            return;
        }

        while (true) {
            System.out.println("*****会員一覧*****");
            System.out.printf("%-4s %-14s %-10s %-15s%n", "No.", "会員ID", "氏名", "電話番号");
            int index = 1;
            for (Member member : members) {
                System.out.printf("%-4d %-14s %-10s %-15s%n",
                    index++,
                    member.getId(),
                    member.getName(),
                    member.getPhone());
            }
            System.out.println();
            System.out.println("1: 会員情報検索");
            System.out.println("0: 会員情報管理メニューに戻る");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            if (choice == 1) {
                memberSearchFlow();
            } else if (choice == 0) {
                return;
            } else {
                System.out.println("無効な入力です。再度入力してください。");
            }
        }
    }

    /*
     * 関数名            : modifyOrDeleteMemberFlow
     * 機能              : 【D-1121, 1123】指定された会員IDに基づき、会員情報の変更または削除のフローを管理する
     * 入力パラメータ    : なし
     * 出力パラメータ    : なし
     * 戻り値            : void
     * 特記事項          : 
     *                      - ユーザーが "0" を入力した場合、会員情報管理メニューに戻る。
     *                      - 指定された会員IDが存在しない場合、エラーメッセージを表示し、再入力を促す。
     *                      - 会員情報が確認された後、ユーザーは情報の変更または削除を選択できる。
     *                      - 選択に応じて、modifyMember または deleteMember メソッドを呼び出す。
     *                      - 操作完了後、スタッフメインメニューに戻る。
     */
    private static void modifyOrDeleteMemberFlow() {
        // このメソッドは使用しません。modifyMemberFlowとdeleteMemberFlowを使用してください。
    }

    /*
     * 関数名            : modifyMemberFlow
     * 機能              : 【D-1125】会員情報変更画面を表示し、会員情報を変更する
     */
    private static void modifyMemberFlow() {
        while (true) {
            System.out.println("*****会員情報変更*****");
            System.out.print("会員IDを入力してください（戻る: 0）＞ ");
            String memberId = scanner.nextLine().trim();

            if (memberId.equals("0")) {
                return;
            }

            Member member = memberManager.searchMemberById(memberId);
            if (member == null) {
                System.out.println("会員が見つかりません。");
                continue;
            }

            System.out.println("***会員情報***");
            System.out.println("会員ID: " + member.getId());
            System.out.println("氏名: " + member.getName());
            System.out.println("住所: " + member.getAddress());
            System.out.println("電話番号: " + member.getPhone());
            System.out.println("生年月日: " + formatBirthDate(member.getBirthDate()));
            System.out.println();
            System.out.println("1: 情報変更");
            System.out.println("0: 会員情報管理メニューに戻る");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            if (choice == 1) {
                modifyMember(member);
                return;
            } else if (choice == 0) {
                return;
            } else {
                System.out.println("無効な入力です。再度入力してください。");
            }
        }
    }

    /*
     * 関数名            : deleteMemberFlow
     * 機能              : 【D-1127】会員削除画面を表示し、会員を削除する
     */
    private static void deleteMemberFlow() {
        while (true) {
            System.out.println("*****会員削除*****");
            System.out.print("会員IDを入力してください（戻る: 0）＞ ");
            String memberId = scanner.nextLine().trim();

            if (memberId.equals("0")) {
                return;
            }

            Member member = memberManager.searchMemberById(memberId);
            if (member == null) {
                System.out.println("会員が見つかりません。");
                continue;
            }

            System.out.println("***会員情報***");
            System.out.println("会員ID: " + member.getId());
            System.out.println("氏名: " + member.getName());
            System.out.println();

            deleteMember(member);
            return;
        }
    }
    /*
     * 関数名            : modifyMember
     * 機能              : 【D-1125】指定された会員の情報を変更し、更新内容を保存する
     * 入力パラメータ    : 
     *                      Member member : 変更対象の会員オブジェクト
     * 出力パラメータ    : なし
     * 戻り値            : void
     * 特記事項          : 
     *                      - ユーザーが情報変更を選択した場合、各項目の新しい値を入力として受け取る。
     *                      - 未入力の項目は変更されない。
     *                      - 変更内容の確認後、MemberManager の saveMembers メソッドを呼び出して変更を保存する。
     *                      - 保存に成功した場合、スタッフメインメニューに戻る。
     *                      - 保存中に IOException が発生した場合、エラーメッセージを表示する。
     */
    private static void modifyMember(Member member) {
        System.out.println("変更項目を入力してください。未入力の項目は変更されません。");

        System.out.print("氏名: " + member.getName() + " ＞ ");
        String newName = scanner.nextLine().trim();
        if (!newName.isEmpty()) {
            member.setName(newName);
        }

        System.out.print("住所: " + member.getAddress() + " ＞ ");
        String newAddress = scanner.nextLine().trim();
        if (!newAddress.isEmpty()) {
            member.setAddress(newAddress);
        }

        System.out.print("電話番号: " + member.getPhone() + " ＞ ");
        String newPhone = scanner.nextLine().trim();
        if (!newPhone.isEmpty()) {
            if (newPhone.matches("\\d{3}-\\d{4}-\\d{4}")) {
                member.setPhone(newPhone);
            } else {
                System.out.println("電話番号の形式が正しくありません。変更をスキップします。");
            }
        }

        System.out.print("生年月日（YYYYMMDD）: " + member.getBirthDate() + " ＞ ");
        String newBirthDate = scanner.nextLine().trim();
        if (!newBirthDate.isEmpty()) {
            if (Common.isValidDate8(newBirthDate)) {
                member.setBirthDate(newBirthDate);
            } else {
                System.out.println("無効な日付です。変更をスキップします。");
            }
        }

        // 変更確認画面
        while (true) {
            System.out.println("*****会員情報変更確認*****");
            System.out.println("会員ID: " + member.getId());
            System.out.println("氏名: " + member.getName());
            System.out.println("住所: " + member.getAddress());
            System.out.println("電話番号: " + member.getPhone());
            System.out.println("生年月日: " + formatBirthDate(member.getBirthDate()));
            System.out.println("1: 変更を確定");
            System.out.println("0: 会員情報管理メニューに戻る");
            System.out.println("2: 会員情報変更画面に戻る");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            if (choice == 1) {
                try {
                    memberManager.saveMembers();
                    System.out.println("会員情報が変更されました。");
                } catch (IOException e) {
                    System.out.println("会員情報の保存に失敗しました: " + e.getMessage());
                }
                return;
            } else if (choice == 0) {
                return;
            } else if (choice == 2) {
                modifyMemberFlow();
                return;
            } else {
                System.out.println("無効な入力です。再度入力してください。");
            }
        }
    }
    /*
     * 関数名            : deleteMember
     * 機能              : 【D-1127】指定された会員を削除し、CSVファイルを更新する
     * 入力パラメータ    : 
     *                      Member member : 削除対象の会員オブジェクト
     * 出力パラメータ    : なし
     * 戻り値            : void
     * 特記事項          : 
     *                      - ユーザーの確認に基づき、会員の削除を実行する。
     *                      - 削除が成功した場合、スタッフメインメニューに戻る。
     *                      - 削除が失敗した場合、エラーメッセージを表示する。
     *                      - 削除操作後、MemberManager の deleteMemberById メソッドを呼び出してCSVファイルを更新する。
     */
    private static void deleteMember(Member member) {
        while (true) {
            System.out.println("*****会員情報削除確認*****");
            System.out.println("削除してもよろしいですか？(Y/N)");
            System.out.print("入力＞ ");
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.equals("Y")) {
                if (memberManager.deleteMemberById(member.getId())) {
                    System.out.println("会員情報を削除しました。");
                } else {
                    System.out.println("会員情報の削除に失敗しました。");
                }
                return;
            } else if (input.equals("N")) {
                System.out.println("削除をキャンセルしました。");
                return;
            } else {
                System.out.println("無効な入力です。'Y' または 'N' を入力してください。");
            }
        }
    }

    private static String formatBirthDate(String birthDate) {
        if (birthDate.length() == 8) {
            return birthDate.substring(0, 4) + "/" + birthDate.substring(4, 6) + "/" + birthDate.substring(6, 8);
        }
        return birthDate; // Return original if invalid
    }

    private static boolean confirmExit() {
        while (true) {
            System.out.print("プログラムを終了してもよろしいですか？(Y / N)＞ ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("Y")) {
                return true;
            } else if (input.equals("N")) {
                return false;
            } else {
                System.out.println("無効な入力です。'Y' または 'N' を入力してください。");
            }
        }
    }

    /*
     * 関数名            : memberSearchFlow
     * 機能              : 会員情報検索画面を表示し、検索結果を表示する
     * 入力パラメータ    : なし
     * 出力パラメータ    : なし
     * 戻り値            : void
     * 特記事項          :
     *                      - 氏名またはIDで検索できる
     *                      - 検索結果ではID、氏名、住所、電話番号、延滞状況を表示
     *                      - 貸出日または延滞料金で昇順・降順ソートが可能
     */
    private static void memberSearchFlow() {
        while (true) {
            System.out.println("*****会員情報検索*****");
            System.out.print("検索キーワード（会員IDまたは氏名）を入力してください（戻る: 0）＞ ");
            String keyword = scanner.nextLine().trim();

            if (keyword.equals("0")) {
                return;
            }

            if (keyword.isEmpty()) {
                System.out.println("検索キーワードを入力してください。");
                continue;
            }

            List<Member> searchResults = memberManager.searchMembersByKeyword(keyword);

            if (searchResults.isEmpty()) {
                System.out.println("該当する会員が見つかりませんでした。");
                continue;
            }

            // 検索結果を表示
            displaySearchResults(searchResults);
            return;
        }
    }

    /*
     * 関数名            : displaySearchResults
     * 機能              : 検索結果を表示し、ソート機能を提供する
     */
    private static void displaySearchResults(List<Member> searchResults) {
        // 会員の延滞情報を含む検索結果リストを作成
        List<MemberSearchResult> results = new ArrayList<>();
        for (Member member : searchResults) {
            results.add(new MemberSearchResult(member, goods));
        }

        while (true) {
            System.out.println("*****会員情報検索結果*****");
            System.out.printf("%-4s %-14s %-10s %-20s %-15s %-10s %-10s%n",
                "No.", "会員ID", "氏名", "住所", "電話番号", "延滞状況", "延滞料金");

            int index = 1;
            for (MemberSearchResult result : results) {
                System.out.printf("%-4d %-14s %-10s %-20s %-15s %-10s %-10s%n",
                    index++,
                    result.member.getId(),
                    result.member.getName(),
                    truncateString(result.member.getAddress(), 18),
                    result.member.getPhone(),
                    result.overdueStatus,
                    result.overdueFee > 0 ? result.overdueFee + "円" : "-");
            }

            System.out.println();
            System.out.println("1: 貸出日で並び替え");
            System.out.println("2: 延滞料金で並び替え");
            System.out.println("0: 会員一覧画面に戻る");
            System.out.print("入力＞ ");
            int choice = Common.readInt(scanner);

            if (choice == 1) {
                sortByLendDate(results);
            } else if (choice == 2) {
                sortByOverdueFee(results);
            } else if (choice == 0) {
                return;
            } else {
                System.out.println("無効な入力です。再度入力してください。");
            }
        }
    }

    /*
     * 関数名            : sortByLendDate
     * 機能              : 貸出日でソートする
     */
    private static void sortByLendDate(List<MemberSearchResult> results) {
        System.out.println("*****並び替え順選択*****");
        System.out.println("1: 昇順（古い順）");
        System.out.println("2: 降順（新しい順）");
        System.out.println("0: 戻る");
        System.out.print("入力＞ ");
        int order = Common.readInt(scanner);

        if (order == 1) {
            results.sort(Comparator.comparing(r -> r.earliestLendDate != null ? r.earliestLendDate : "99999999"));
            System.out.println("貸出日の昇順で並び替えました。");
        } else if (order == 2) {
            results.sort((r1, r2) -> {
                String d1 = r1.earliestLendDate != null ? r1.earliestLendDate : "00000000";
                String d2 = r2.earliestLendDate != null ? r2.earliestLendDate : "00000000";
                return d2.compareTo(d1);
            });
            System.out.println("貸出日の降順で並び替えました。");
        }
    }

    /*
     * 関数名            : sortByOverdueFee
     * 機能              : 延滞料金でソートする
     */
    private static void sortByOverdueFee(List<MemberSearchResult> results) {
        System.out.println("*****並び替え順選択*****");
        System.out.println("1: 昇順（少ない順）");
        System.out.println("2: 降順（多い順）");
        System.out.println("0: 戻る");
        System.out.print("入力＞ ");
        int order = Common.readInt(scanner);

        if (order == 1) {
            results.sort(Comparator.comparingInt(r -> r.overdueFee));
            System.out.println("延滞料金の昇順で並び替えました。");
        } else if (order == 2) {
            results.sort((r1, r2) -> Integer.compare(r2.overdueFee, r1.overdueFee));
            System.out.println("延滞料金の降順で並び替えました。");
        }
    }

    /*
     * 関数名            : truncateString
     * 機能              : 文字列を指定した長さに切り詰める
     */
    private static String truncateString(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 2) + "..";
    }

    /*
     * 会員検索結果を保持するクラス
     * 延滞情報も含む
     */
    private static class MemberSearchResult {
        Member member;
        String overdueStatus;      // 延滞状況（"延滞あり" / "延滞なし" / "貸出なし"）
        int overdueFee;            // 延滞料金
        String earliestLendDate;   // 最も古い貸出日（ソート用）

        private static final int RENTAL_PERIOD_DAYS = 7;     // レンタル期間（日）
        private static final int OVERDUE_FEE_PER_DAY = 100;  // 延滞料金（1日あたり）

        MemberSearchResult(Member member, Goods goodsManager) {
            this.member = member;
            calculateOverdueInfo(goodsManager);
        }

        private void calculateOverdueInfo(Goods goodsManager) {
            List<Goods.Product> memberProducts = new ArrayList<>();
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

            // 会員が借りている商品を検索
            for (Goods.Product product : goodsManager.getGoodsList()) {
                if (product.getLendStatus().equals("1") &&
                    product.getLendMemberId().equals(member.getId())) {
                    memberProducts.add(product);
                }
            }

            if (memberProducts.isEmpty()) {
                this.overdueStatus = "貸出なし";
                this.overdueFee = 0;
                this.earliestLendDate = null;
                return;
            }

            int totalOverdueFee = 0;
            boolean hasOverdue = false;
            String earliest = null;

            for (Goods.Product product : memberProducts) {
                String lendDate = product.getLendReturnDate();
                if (earliest == null || lendDate.compareTo(earliest) < 0) {
                    earliest = lendDate;
                }

                // 延滞日数を計算
                int overdueDays = calculateOverdueDays(lendDate, today);
                if (overdueDays > 0) {
                    hasOverdue = true;
                    totalOverdueFee += overdueDays * OVERDUE_FEE_PER_DAY;
                }
            }

            this.earliestLendDate = earliest;
            this.overdueFee = totalOverdueFee;
            this.overdueStatus = hasOverdue ? "延滞あり" : "延滞なし";
        }

        private int calculateOverdueDays(String lendDateStr, String todayStr) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
                LocalDate lendDate = LocalDate.parse(lendDateStr, formatter);
                LocalDate today = LocalDate.parse(todayStr, formatter);
                LocalDate dueDate = lendDate.plusDays(RENTAL_PERIOD_DAYS);

                long daysBetween = ChronoUnit.DAYS.between(dueDate, today);
                return daysBetween > 0 ? (int) daysBetween : 0;
            } catch (Exception e) {
                return 0;
            }
        }
    }
}
