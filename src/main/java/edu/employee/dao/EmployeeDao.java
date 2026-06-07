package edu.employee.dao;

import edu.employee.vo.EmployeeVO;

import java.sql.SQLException;
import java.util.List;

public interface EmployeeDao {

    public List<EmployeeVO> getDepartmentEmployees(String department) throws SQLException;

    public List<EmployeeVO> getDepartmentAvgSalary() throws SQLException;

    public List<EmployeeVO> getWorkingEmployees() throws SQLException;

    public int increaseSalary(String department) throws SQLException;

    public List<EmployeeVO> getEmployeesWithoutPhone() throws SQLException;
}
