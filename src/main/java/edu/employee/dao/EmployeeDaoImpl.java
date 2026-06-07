package edu.employee.dao;

import edu.common.JDBCUtil;
import edu.employee.vo.EmployeeVO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDaoImpl implements EmployeeDao {

    private Connection conn = JDBCUtil.getConnection();


    @Override
    public List<EmployeeVO> getDepartmentEmployees(String department) throws SQLException {
        List<EmployeeVO> employeeList = new ArrayList<>();

        String sql = "select\n" +
                "e.emp_name,\n" +
                "d.dept_title,\n" +
                "j.JOB_NAME,\n" +
                "ifnull(e.bonus,'보너스 없음') bonus,\n" +
                "CASE\n" +
                "           WHEN e.ENT_YN = 'N' THEN '재직'\n" +
                "           WHEN e.ENT_YN = 'Y' THEN '퇴사'\n" +
                "       END AS 상태\n" +
                "from employee e\n" +
                "left join department d\n" +
                "on e.dept_code = d.dept_id\n" +
                "join job j\n" +
                "on e.JOB_CODE = j.JOB_CODE\n" +
                "where d.DEPT_TITLE = ? " +
                "order by e.bonus desc;";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, department);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmployeeVO employee = new EmployeeVO();

                employee.setEmpName(rs.getString("emp_name"));
                employee.setDeptTitle(rs.getString("dept_title"));
                employee.setJobName(rs.getString("JOB_NAME"));
                employee.setBonus(rs.getString("bonus"));
                employee.setEntYn(rs.getString("상태"));
                employeeList.add(employee);
            }

            return employeeList;
        }
    }

    @Override
    public List<EmployeeVO> getDepartmentAvgSalary() throws SQLException {
        List<EmployeeVO> employeeList = new ArrayList<>();

        String sql = "select d.DEPT_TITLE,j.JOB_NAME,count(e.job_code) jc, round(avg(e.SALARY)) sa from employee e\n" +
                "join department d\n" +
                "on d.DEPT_ID = e.DEPT_CODE\n" +
                "join job j\n" +
                "on j.JOB_CODE = e.JOB_CODE\n" +
                "where ENT_DATE is null\n" +
                "group by e.dept_code, e.job_code\n" +
                "having avg(e.SALARY) >= 3000000\n" +
                "order by avg(e.SALARY) desc";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmployeeVO employee = new EmployeeVO();

                employee.setDeptTitle(rs.getString("DEPT_TITLE"));
                employee.setJobName(rs.getString("JOB_NAME"));
                employee.setEmployeeCount(rs.getInt("jc"));
                employee.setAvgSalary(rs.getInt("sa"));

                employeeList.add(employee);
            }

            return employeeList;
        }
    }

    @Override
    public List<EmployeeVO> getWorkingEmployees() throws SQLException {
        List<EmployeeVO> employeeList = new ArrayList<>();

        String sql = "select d.DEPT_TITLE,j.JOB_NAME,e.EMP_NAME,e.SALARY from employee e\n" +
                "left join job j\n" +
                "on j.JOB_CODE = e.JOB_CODE\n" +
                "left join department d\n" +
                "on e.DEPT_CODE = d.DEPT_ID\n" +
                "where ENT_DATE is null\n" +
                "order by j.JOB_NAME\n" +
                "limit 10\n";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmployeeVO employee = new EmployeeVO();

                employee.setDeptTitle(rs.getString("DEPT_TITLE"));
                employee.setJobName(rs.getString("JOB_NAME"));
                employee.setEmpName(rs.getString("EMP_NAME"));
                employee.setSalary(rs.getInt("SALARY"));

                employeeList.add(employee);
            }
            return employeeList;
        }
    }

    @Override
    public int increaseSalary(String department) throws SQLException{
        String sql = "update employee set salary=salary*1.1 where dept_code = ? ";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, department);
            int result = pstmt.executeUpdate();

            if(result > 0) conn.commit();

            return result;
        }
    }

    @Override
    public List<EmployeeVO> getEmployeesWithoutPhone() throws SQLException {
        List<EmployeeVO> employeeList = new ArrayList<>();

        String sql = "select e.EMP_NAME 사원명, ifnull(e.phone,'없음') 휴대폰번호,d.DEPT_TITLE 부서명\n" +
                " from employee e \n" +
                "inner join department d\n" +
                "on e.DEPT_CODE = d.dept_id\n" +
                "where phone is null\n" +
                "order by EMP_NAME desc";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EmployeeVO employee = new EmployeeVO();

                employee.setEmpName(rs.getString("사원명"));
                employee.setPhone(rs.getString("휴대폰번호"));
                employee.setDeptTitle(rs.getString("부서명"));

                employeeList.add(employee);
            }

            return employeeList;
        }
    }
}
