#include <stdio.h>
#include <unistd.h>
#include <stdlib.h>
#include <assert.h>
#include <inttypes.h>
#include <pthread.h>

#include "teller.h"
#include "account.h"
#include "error.h"
#include "debug.h"
#include "branch.h"
#include "report.h"

/*
 * deposit money into an account
 */
int
Teller_DoDeposit(Bank *bank, AccountNumber accountNum, AccountAmount amount)
{
  assert(amount >= 0);
  Account *account = Account_LookupByNumber(bank, accountNum);
  if (account == NULL) return ERROR_ACCOUNT_NOT_FOUND;

  Account_Adjust(bank, account, amount, 1);

  Report_Transfer(bank, 0, accountNum, amount);
  return ERROR_SUCCESS;
}

/*
 * withdraw money from an account
 */
int
Teller_DoWithdraw(Bank *bank, AccountNumber accountNum, AccountAmount amount)
{
  assert(amount >= 0);
  Account *account = Account_LookupByNumber(bank, accountNum);
  if (account == NULL) return ERROR_ACCOUNT_NOT_FOUND;

  Account_Adjust(bank, account, -amount, 1);

  Report_Transfer(bank, 0, accountNum, -amount);
  return ERROR_SUCCESS;
}

/*
 * do a tranfer from one account to another account
 */
int Teller_DoTransfer(Bank *bank, AccountNumber srcAccountNum,
                      AccountNumber dstAccountNum, AccountAmount amount) {
  assert(amount >= 0);
  if (srcAccountNum == dstAccountNum) return ERROR_SUCCESS;

  Account *srcAcct = Account_LookupByNumber(bank, srcAccountNum);
  Account *dstAcct = Account_LookupByNumber(bank, dstAccountNum);
  if (srcAcct == NULL || dstAcct == NULL) return ERROR_ACCOUNT_NOT_FOUND;

  BranchID srcBranch = AccountNum_GetBranchID(srcAccountNum);
  BranchID dstBranch = AccountNum_GetBranchID(dstAccountNum);
  int sameBranch = Account_IsSameBranch(srcAccountNum, dstAccountNum);

  Account *first = (srcAcct < dstAcct) ? srcAcct : dstAcct;
  Account *second = (srcAcct < dstAcct) ? dstAcct : srcAcct;

  pthread_mutex_lock(&first->lock);
  pthread_mutex_lock(&second->lock);

  if (!sameBranch) {
    Branch *firstBranch = (srcBranch < dstBranch) ? &bank->branches[srcBranch] : &bank->branches[dstBranch];
    Branch *secondBranch = (srcBranch < dstBranch) ? &bank->branches[dstBranch] : &bank->branches[srcBranch];
    
    pthread_mutex_lock(&firstBranch->lock);
    if (srcBranch != dstBranch) {  
      pthread_mutex_lock(&secondBranch->lock);
    }
  }

  if (amount > srcAcct->balance) {
    if (!sameBranch) {
      Branch *firstBranch = (srcBranch < dstBranch) ? &bank->branches[srcBranch] : &bank->branches[dstBranch];
      Branch *secondBranch = (srcBranch < dstBranch) ? &bank->branches[dstBranch] : &bank->branches[srcBranch];
      if (srcBranch != dstBranch) {
        pthread_mutex_unlock(&secondBranch->lock);
      }
      pthread_mutex_unlock(&firstBranch->lock);
    }
    pthread_mutex_unlock(&second->lock);
    pthread_mutex_unlock(&first->lock);
    return ERROR_INSUFFICIENT_FUNDS;
  }

  srcAcct->balance -= amount;
  dstAcct->balance += amount;

  if (!sameBranch) {
    bank->branches[srcBranch].balance -= amount;
    bank->branches[dstBranch].balance += amount;
    
    Branch *firstBranch = (srcBranch < dstBranch) ? &bank->branches[srcBranch] : &bank->branches[dstBranch];
    Branch *secondBranch = (srcBranch < dstBranch) ? &bank->branches[dstBranch] : &bank->branches[srcBranch];
    if (srcBranch != dstBranch) {
      pthread_mutex_unlock(&secondBranch->lock);
    }
    pthread_mutex_unlock(&firstBranch->lock);
  }

  pthread_mutex_unlock(&second->lock);
  pthread_mutex_unlock(&first->lock);

  Report_Transfer(bank, 0, srcAccountNum, -amount);
  Report_Transfer(bank, 0, dstAccountNum, amount);
  return ERROR_SUCCESS;
}
