package com.nuist.test.DAO;
import com.nuist.test.Entity.PlayerTable;

public interface PlayerDAO {
	PlayerTable findByPid(Integer pid);
	PlayerTable findByUsernameAndPassword(String username,String password);
}

